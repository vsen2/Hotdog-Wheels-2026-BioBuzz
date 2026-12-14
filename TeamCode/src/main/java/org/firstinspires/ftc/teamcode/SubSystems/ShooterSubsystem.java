package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.SubsystemBase;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.RobotConstants;

import com.qualcomm.robotcore.hardware.VoltageSensor;

/**
 * Subsystem responsible for controlling the robot's dual shooter mechanism
 * (top and bottom flywheel motors) using DcMotorEx closed-loop PIDF control and gate servo.
 */
public class ShooterSubsystem extends SubsystemBase {
    private DcMotorEx shooterMotor;  // Top motor ("shooterTop")
    private DcMotorEx shooterMotor2; // Bottom motor ("shooterBottom")
    private Servo gate;               // Gate servo ("gate")
    private VoltageSensor voltageSensor; // Battery voltage sensor for live compensation

    private double setpoint = 0.0;         // Target speed starts at 0.0 (OFF)
    private final double speedStep = 0.05; // Increment for speed adjustments

    public static final double OPEN_POSITION = RobotConstants.Teleop.FEED;        // Position when open (0.5)
    public static final double CLOSED_POSITION = RobotConstants.Teleop.STOW_FEEDER; // Position when closed (0.0)

    // PIDF Coefficients for Custom Software Velocity Control
    public static double P = 0.0022;
    public static double I = 0.0;
    public static double D = 0.0;
    public static double F = 0.00056;

    // Maximum achievable velocity in encoder ticks per second (~2800 ticks/sec for 6000 RPM goBILDA motor)
    public static double MAX_TICKS_PER_SEC = 2800.0;

    /**
     * Standard constructor for dual shooter DcMotorEx motors using HardwareMap.
     */
    public ShooterSubsystem(HardwareMap hardwareMap) {
        try {
            this.voltageSensor = hardwareMap.voltageSensor.iterator().next();
        } catch (Exception ignored) {}

        try {
            this.shooterMotor = hardwareMap.get(DcMotorEx.class, RobotConstants.Hardware.SHOOTER_MOTOR_1);
            this.shooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);
            // Must use RUN_WITHOUT_ENCODER for custom PIDF loop!
            this.shooterMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            this.shooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        } catch (Exception ignored) {}

        try {
            this.shooterMotor2 = hardwareMap.get(DcMotorEx.class, RobotConstants.Hardware.SHOOTER_MOTOR_2);
            this.shooterMotor2.setDirection(DcMotorSimple.Direction.FORWARD);
            // Must use RUN_WITHOUT_ENCODER for custom PIDF loop!
            this.shooterMotor2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            this.shooterMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        } catch (Exception ignored) {}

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

    public ShooterSubsystem(HardwareMap hardwareMap, Telemetry telemetry) {
        this(hardwareMap);
    }

    /**
     * String[] constructor fallback for custom motor/servo names.
     */
    public ShooterSubsystem(String[] shooter, HardwareMap hardwareMap) {
        try {
            this.voltageSensor = hardwareMap.voltageSensor.iterator().next();
        } catch (Exception ignored) {}

        String motor1Name = (shooter != null && shooter.length > 0) ? shooter[0] : RobotConstants.Hardware.SHOOTER_MOTOR_1;
        String motor2Name = (shooter != null && shooter.length > 4) ? shooter[4] : RobotConstants.Hardware.SHOOTER_MOTOR_2;

        try {
            this.shooterMotor = hardwareMap.get(DcMotorEx.class, motor1Name);
            this.shooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);
            this.shooterMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        } catch (Exception ignored) {}

        try {
            this.shooterMotor2 = hardwareMap.get(DcMotorEx.class, motor2Name);
            this.shooterMotor2.setDirection(DcMotorSimple.Direction.FORWARD);
            this.shooterMotor2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        } catch (Exception ignored) {}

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

    public ShooterSubsystem(String[] shooter, HardwareMap hardwareMap, Telemetry telemetry) {
        this(shooter, hardwareMap);
    }

    /**
     * Configures PIDF coefficients for closed-loop velocity control.
     */
    public void setPIDF(double p, double i, double d, double f) {
        P = p; I = i; D = d; F = f;
    }

    @Override
    public void periodic() {
        super.periodic();
        
        // Execute the custom software PIDF loop with automatic Voltage Compensation
        if (setpoint > 0.0) {
            double targetVelocityTicksPerSec = this.setpoint * MAX_TICKS_PER_SEC;
            
            double m1Vel = shooterMotor != null ? Math.abs(shooterMotor.getVelocity()) : 0.0;
            double m2Vel = shooterMotor2 != null ? Math.abs(shooterMotor2.getVelocity()) : 0.0;
            double avgVel = (shooterMotor != null && shooterMotor2 != null) ? (m1Vel + m2Vel) / 2.0 : (shooterMotor != null ? m1Vel : m2Vel);
            
            double errorTicks = targetVelocityTicksPerSec - avgVel;
            
            // Real-time Voltage Compensation scaling for Feedforward (based on 12.0V nominal baseline)
            double currentVoltage = (voltageSensor != null) ? voltageSensor.getVoltage() : 12.0;
            double compensatedF = F * (12.0 / Math.max(currentVoltage, 9.0));

            // Calculate custom PIDF power with compensated Feedforward
            double power = (errorTicks * P) + (targetVelocityTicksPerSec * compensatedF);
            power = Math.max(0.0, Math.min(1.0, power));
            
            if (shooterMotor != null) {
                shooterMotor.setPower(power);
            }
            if (shooterMotor2 != null) {
                shooterMotor2.setPower(power);
            }
        }
    }

    /**
     * Set target flywheel motor speed (normalized 0.0 to 1.0).
     */
    public void setShooterMotor(double speed) {
        this.setpoint = Math.max(0.0, Math.min(1.0, speed));
        
        if (this.setpoint == 0.0) {
            if (shooterMotor != null) shooterMotor.setPower(0.0);
            if (shooterMotor2 != null) shooterMotor2.setPower(0.0);
        }
    }

    private double targetRPM = 3200.0; // Default desired target RPM

    /**
     * Sets target shooter velocity directly by target RPM (e.g. 3600 RPM).
     *
     * @param targetRPM Desired motor speed in RPM (e.g. 3600.0)
     */
    public void setShooterTargetRPM(double targetRPM) {
        this.targetRPM = Math.max(0.0, targetRPM);
        double cpr = 28.0; 
        double targetTicksPerSec = (this.targetRPM * cpr) / 60.0;
        
        this.setpoint = targetTicksPerSec / MAX_TICKS_PER_SEC;

        if (this.targetRPM == 0.0) {
            if (shooterMotor != null) shooterMotor.setPower(0.0);
            if (shooterMotor2 != null) shooterMotor2.setPower(0.0);
        }
    }

    /**
     * Increases desired shooter target RPM by delta (e.g. +250 RPM).
     */
    public void increaseTargetRPM(double deltaRPM) {
        setShooterTargetRPM(this.targetRPM + deltaRPM);
    }

    /**
     * Decreases desired shooter target RPM by delta (e.g. -250 RPM).
     */
    public void decreaseTargetRPM(double deltaRPM) {
        setShooterTargetRPM(Math.max(0.0, this.targetRPM - deltaRPM));
    }

    public double getTargetRPM() {
        return targetRPM;
    }

    /**
     * Toggles shooter ON (at current targetRPM) or OFF (0 RPM).
     */
    public void toggleShooter() {
        if (getTargetSpeed() > 0.0) {
            stopShooter();
        } else {
            setShooterTargetRPM(targetRPM > 0 ? targetRPM : 3200.0);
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
    }

    /**
     * Stops both shooter flywheel motors (sets target speed to 0.0).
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
     * Calculates average actual RPM for both shooter motors from encoder velocity.
     */
    public double getRPM() {
        double m1 = (shooterMotor != null) ? Math.abs((shooterMotor.getVelocity() * 60.0) / 28.0) : 0.0;
        double m2 = (shooterMotor2 != null) ? Math.abs((shooterMotor2.getVelocity() * 60.0) / 28.0) : 0.0;
        if (shooterMotor != null && shooterMotor2 != null) {
            return (m1 + m2) / 2.0;
        }
        return m1 != 0.0 ? m1 : m2;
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

    public Servo getGate() {
        return gate;
    }
}
