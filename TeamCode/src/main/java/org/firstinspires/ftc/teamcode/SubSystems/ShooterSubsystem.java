package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.Motor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.RobotConstants;

/**
 * Subsystem responsible for controlling the robot's dual shooter mechanism
 * (top and bottom flywheel motors) using DcMotorEx closed-loop PIDF control and gate servo.
 */
public class ShooterSubsystem extends SubsystemBase {
    private DcMotorEx shooterMotor;  // Top motor ("shooterTop")
    private DcMotorEx shooterMotor2; // Bottom motor ("shooterBottom")
    private Servo gate;               // Gate servo ("gate")
    private final Motor intakeMotorBack; // Back intake motor ("intakeBack")

    private double setpoint = 0.0;         // Target speed starts at 0.0 (OFF)
    private final double speedStep = 0.05; // Increment for speed adjustments
    private Telemetry telemetry;

    public static final double OPEN_POSITION = RobotConstants.Teleop.FEED;        // Position when open (0.5)
    public static final double CLOSED_POSITION = RobotConstants.Teleop.STOW_FEEDER; // Position when closed (0.0)

    // PIDF Coefficients for Velocity Control
    public static double P = 10.0;
    public static double I = 0.0;
    public static double D = 0.0;
    public static double F = 12.0;

    // Maximum achievable velocity in encoder ticks per second (~2800 ticks/sec for 6000 RPM goBILDA motor)
    public static double MAX_TICKS_PER_SEC = 2800.0;

    /**
     * Standard constructor for dual shooter DcMotorEx motors using HardwareMap and Telemetry.
     */
    public ShooterSubsystem(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;

        try {
            this.shooterMotor = hardwareMap.get(DcMotorEx.class, RobotConstants.Hardware.SHOOTER_MOTOR_1);
            this.shooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);
            this.shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            this.shooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        } catch (Exception ignored) {}

        try {
            this.shooterMotor2 = hardwareMap.get(DcMotorEx.class, RobotConstants.Hardware.SHOOTER_MOTOR_2);
            this.shooterMotor2.setDirection(DcMotorSimple.Direction.FORWARD);
            this.shooterMotor2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            this.shooterMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        } catch (Exception ignored) {}

        // Initialize back intake motor
        this.intakeMotorBack = new Motor(hardwareMap, RobotConstants.Hardware.INTAKE_MOTOR_BACK);

        // Set initial PIDF coefficients for velocity control
        setPIDF(P, I, D, F);

        // Initialize Gate Servo
        try {
            this.gate = hardwareMap.get(Servo.class, RobotConstants.Hardware.GATE_SERVO);
        } catch (Exception ignored) {}

        // Ensure motors are OFF and gate is CLOSED by default
        stopShooter();
        closeGate();
    }

    public ShooterSubsystem(HardwareMap hardwareMap) {
        this(hardwareMap, null);
    }

    /**
     * String[] constructor fallback for custom motor/servo names.
     */
    public ShooterSubsystem(String[] shooter, HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;
        String motor1Name = (shooter != null && shooter.length > 0) ? shooter[0] : RobotConstants.Hardware.SHOOTER_MOTOR_1;
        String motor2Name = (shooter != null && shooter.length > 4) ? shooter[4] : RobotConstants.Hardware.SHOOTER_MOTOR_2;

        try {
            this.shooterMotor = hardwareMap.get(DcMotorEx.class, motor1Name);
            this.shooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);
            this.shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        } catch (Exception ignored) {}

        try {
            this.shooterMotor2 = hardwareMap.get(DcMotorEx.class, motor2Name);
            this.shooterMotor2.setDirection(DcMotorSimple.Direction.FORWARD);
            this.shooterMotor2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        } catch (Exception ignored) {}

        this.intakeMotorBack = new Motor(hardwareMap, RobotConstants.Hardware.INTAKE_MOTOR_BACK);

        setPIDF(P, I, D, F);

        if (shooter != null && shooter.length > 1) {
            try {
                this.gate = hardwareMap.get(Servo.class, shooter[1]);
            } catch (Exception ignored) {}
        } else {
            try {
                this.gate = hardwareMap.get(Servo.class, RobotConstants.Hardware.GATE_SERVO);
            } catch (Exception ignored) {}
        }

        closeGate();
    }

    public ShooterSubsystem(String[] shooter, HardwareMap hardwareMap) {
        this(shooter, hardwareMap, null);
    }

    public void setTelemetry(Telemetry telemetry) {
        this.telemetry = telemetry;
    }

    /**
     * Configures PIDF coefficients for closed-loop velocity control.
     */
    public void setPIDF(double p, double i, double d, double f) {
        P = p; I = i; D = d; F = f;
        PIDFCoefficients coefficients = new PIDFCoefficients(p, i, d, f);
        if (shooterMotor != null) {
            shooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, coefficients);
        }
        if (shooterMotor2 != null) {
            shooterMotor2.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, coefficients);
        }
    }

    @Override
    public void periodic() {
        super.periodic();
        updateTelemetry();
    }

    /**
     * Set target flywheel motor speed (normalized 0.0 to 1.0).
     */
    public void setShooterMotor(double speed) {
        this.setpoint = Math.max(0.0, Math.min(1.0, speed));
        double targetVelocityTicksPerSec = this.setpoint * MAX_TICKS_PER_SEC;

        if (shooterMotor != null) {
            shooterMotor.setVelocity(targetVelocityTicksPerSec);
        }
        if (shooterMotor2 != null) {
            shooterMotor2.setVelocity(targetVelocityTicksPerSec);
        }

        // Back intake motor turns ON only when shooter motors are ON (> 0.0)
        if (intakeMotorBack != null) {
            if (this.setpoint > 0.0) {
                intakeMotorBack.set(RobotConstants.Teleop.INTAKE_SPEED);
            } else {
                intakeMotorBack.set(0.0);
            }
        }
    }

    /**
     * Sets target shooter velocity directly by target RPM (e.g. 3600 RPM).
     *
     * @param targetRPM Desired motor speed in RPM (e.g. 3600.0)
     */
    public void setShooterTargetRPM(double targetRPM) {
        double cpr = 28.0; // counts per revolution for goBILDA motor
        double targetTicksPerSec = (targetRPM * cpr) / 60.0;
        this.setpoint = targetTicksPerSec / MAX_TICKS_PER_SEC;

        if (shooterMotor != null) {
            shooterMotor.setVelocity(targetTicksPerSec);
        }
        if (shooterMotor2 != null) {
            shooterMotor2.setVelocity(targetTicksPerSec);
        }
        if (intakeMotorBack != null) {
            if (targetRPM > 0.0) {
                intakeMotorBack.set(RobotConstants.Teleop.INTAKE_SPEED);
            } else {
                intakeMotorBack.set(0.0);
            }
        }
    }

    /**
     * Directly sets raw power on shooter motors (e.g. -0.01 for 1% reverse anti-jam during intake).
     */
    public void setShooterRawPower(double power) {
        if (shooterMotor != null) {
            shooterMotor.setPower(power);
        }
        if (shooterMotor2 != null) {
            shooterMotor2.setPower(power);
        }
        if (intakeMotorBack != null) {
            if (power > 0.0) {
                intakeMotorBack.set(RobotConstants.Teleop.INTAKE_SPEED);
            } else {
                intakeMotorBack.set(0.0);
            }
        }
    }

    /**
     * Stops both shooter flywheel motors and back intake motor (sets target speed to 0.0).
     */
    public void stopShooter() {
        setShooterMotor(0.0);
    }

    /**
     * Increase target shooter speed by a step amount.
     */
    public void increaseSpeed(double amount) {
        setShooterMotor(setpoint + amount);
    }

    public void increaseSpeed() {
        increaseSpeed(speedStep);
    }

    /**
     * Decrease target shooter speed by a step amount.
     */
    public void decreaseSpeed(double amount) {
        setShooterMotor(setpoint - amount);
    }

    public void decreaseSpeed() {
        decreaseSpeed(speedStep);
    }

    public double getTargetSpeed() {
        return setpoint;
    }

    public double getSpeed() {
        return shooterMotor != null ? (shooterMotor.getVelocity() / MAX_TICKS_PER_SEC) : 0.0;
    }

    /**
     * Calculates actual RPM for shooter motor 1 from encoder velocity.
     */
    public double getRPM() {
        if (shooterMotor != null) {
            double ticksPerSec = shooterMotor.getVelocity();
            double cpr = 28.0; // goBILDA bare motor encoder counts per revolution
            return Math.abs((ticksPerSec * 60.0) / cpr);
        }
        return 0.0;
    }

    /**
     * Calculates actual RPM for shooter motor 2 from encoder velocity.
     */
    public double getRPM2() {
        if (shooterMotor2 != null) {
            double ticksPerSec = shooterMotor2.getVelocity();
            double cpr = 28.0; // goBILDA bare motor encoder counts per revolution
            return Math.abs((ticksPerSec * 60.0) / cpr);
        }
        return 0.0;
    }

    /**
     * Calculates actual RPM for the back intake motor from encoder velocity.
     */
    public double getIntakeBackRPM() {
        if (intakeMotorBack != null) {
            double ticksPerSec = intakeMotorBack.getCorrectedVelocity();
            double cpr = 28.0; // goBILDA bare motor encoder counts per revolution
            return Math.abs((ticksPerSec * 60.0) / cpr);
        }
        return 0.0;
    }

    /**
     * Set gate servo position.
     */
    public void setGatePosition(double position) {
        if (gate != null) {
            gate.setPosition(position);
        }
    }

    /**
     * Opens gate servo (feeds ball).
     */
    public void openGate() {
        setGatePosition(OPEN_POSITION);
    }

    /**
     * Closes gate servo (stows gate).
     */
    public void closeGate() {
        setGatePosition(CLOSED_POSITION);
    }

    // Compatibility methods for feed / reset
    public void feedShoot() {
        openGate();
    }

    public void resetFeed() {
        closeGate();
    }

    public double getGatePosition() {
        return gate != null ? gate.getPosition() : 0.0;
    }

    public boolean isGateOpen() {
        return Math.abs(getGatePosition() - OPEN_POSITION) < 0.05;
    }

    public DcMotorEx getShooterMotor() {
        return shooterMotor;
    }

    public DcMotorEx getShooterMotor2() {
        return shooterMotor2;
    }

    public Motor getIntakeMotorBack() {
        return intakeMotorBack;
    }

    public Servo getGate() {
        return gate;
    }

    private void updateTelemetry() {
        if (telemetry != null) {
            telemetry.addData("Shooter Target Speed", "%.2f (%.0f%%)", getTargetSpeed(), getTargetSpeed() * 100);
            telemetry.addData("Shooter Motor 1 RPM", "%.0f RPM", getRPM());
            if (shooterMotor2 != null) {
                telemetry.addData("Shooter Motor 2 RPM", "%.0f RPM", getRPM2());
            }
            if (gate != null) {
                telemetry.addData("Gate Position", "%.2f (%s)", getGatePosition(), isGateOpen() ? "OPEN" : "CLOSED");
            }
        }
    }
}
