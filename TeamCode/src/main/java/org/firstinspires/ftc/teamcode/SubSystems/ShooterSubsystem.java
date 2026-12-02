package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.RobotConstants;

/**
 * Subsystem responsible for controlling the robot's dual shooter mechanism
 * (top and bottom flywheel motors) and gate servo.
 */
public class ShooterSubsystem extends SubsystemBase {
    private final Motor shooterMotor;  // Top motor ("shooterTop")
    private final Motor shooterMotor2; // Bottom motor ("shooterBottom")
    private Servo gate;                 // Gate servo ("gate")

    private double setpoint = 0.0;         // Target speed starts at 0.0 (OFF)
    private final double speedStep = 0.05; // Increment for speed adjustments
    private Telemetry telemetry;

    public static final double OPEN_POSITION = RobotConstants.Teleop.FEED;        // Position when open (0.5)
    public static final double CLOSED_POSITION = RobotConstants.Teleop.STOW_FEEDER; // Position when closed (0.0)

    /**
     * Standard constructor for dual shooter motors using HardwareMap and Telemetry.
     */
    public ShooterSubsystem(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;

        // Initialize dual flywheel motors
        this.shooterMotor  = new Motor(hardwareMap, RobotConstants.Hardware.SHOOTER_MOTOR_1);
        this.shooterMotor2 = new Motor(hardwareMap, RobotConstants.Hardware.SHOOTER_MOTOR_2);

        // Reverse the bottom shooter motor so both motors spin in opposite directions to feed/launch
        this.shooterMotor.setInverted(true);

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

        this.shooterMotor  = new Motor(hardwareMap, motor1Name);
        this.shooterMotor2 = new Motor(hardwareMap, motor2Name);
        this.shooterMotor2.setInverted(true);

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

    @Override
    public void periodic() {
        super.periodic();
        updateTelemetry();
    }

    /**
     * Set target flywheel motor speed (clamped between 0.0 and 1.0) for BOTH shooter motors.
     */
    public void setShooterMotor(double speed) {
        this.setpoint = Math.max(0.0, Math.min(1.0, speed));
        if (shooterMotor != null) {
            shooterMotor.set(this.setpoint);
        }
        if (shooterMotor2 != null) {
            shooterMotor2.set(this.setpoint); // Inverted flag handles reverse direction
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
        return shooterMotor != null ? shooterMotor.get() : 0.0;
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

    public Motor getShooterMotor() {
        return shooterMotor;
    }

    public Motor getShooterMotor2() {
        return shooterMotor2;
    }

    public Servo getGate() {
        return gate;
    }

    private void updateTelemetry() {
        if (telemetry != null) {
            telemetry.addData("Shooter Target Speed", "%.2f (%.0f%%)", getTargetSpeed(), getTargetSpeed() * 100);
            telemetry.addData("Shooter Motor 1 Power", "%.2f", getSpeed());
            if (shooterMotor2 != null) {
                telemetry.addData("Shooter Motor 2 Power", "%.2f", shooterMotor2.get());
            }
            if (gate != null) {
                telemetry.addData("Gate Position", "%.2f (%s)", getGatePosition(), isGateOpen() ? "OPEN" : "CLOSED");
            }
        }
    }
}
