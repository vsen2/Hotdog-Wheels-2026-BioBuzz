package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.RobotConstants;

/**
 * Subsystem responsible for controlling the robot's single shooter mechanism
 * and gate servo.
 */
public class ShooterSubsystem extends SubsystemBase {
    private final Motor shooterMotor;
    private Servo gate;

    private double setpoint = RobotConstants.Teleop.FAR_SHOT; // Target speed (0.0 to 1.0)
    private final double speedStep = 0.05;                    // Increment for speed adjustments
    private Telemetry telemetry;

    /**
     * Standard constructor for single shooter using HardwareMap and Telemetry.
     */
    public ShooterSubsystem(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;

        // Initialize single flywheel motor
        this.shooterMotor = new Motor(hardwareMap, RobotConstants.Hardware.SHOOTER_MOTOR_1);

        // Initialize Gate Servo
        try {
            this.gate = hardwareMap.get(Servo.class, RobotConstants.Hardware.GATE_SERVO);
        } catch (Exception ignored) {}
    }

    public ShooterSubsystem(HardwareMap hardwareMap) {
        this(hardwareMap, null);
    }

    /**
     * String[] constructor fallback for custom motor/servo names.
     */
    public ShooterSubsystem(String[] shooter, HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;
        String motorName = (shooter != null && shooter.length > 0) ? shooter[0] : RobotConstants.Hardware.SHOOTER_MOTOR_1;
        this.shooterMotor = new Motor(hardwareMap, motorName);

        if (shooter != null && shooter.length > 1) {
            try {
                this.gate = hardwareMap.get(Servo.class, shooter[1]);
            } catch (Exception ignored) {}
        } else {
            try {
                this.gate = hardwareMap.get(Servo.class, RobotConstants.Hardware.GATE_SERVO);
            } catch (Exception ignored) {}
        }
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
     * Set target flywheel motor speed (clamped between 0.0 and 1.0).
     */
    public void setShooterMotor(double speed) {
        this.setpoint = Math.max(0.0, Math.min(1.0, speed));
        if (shooterMotor != null) {
            shooterMotor.set(this.setpoint);
        }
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
        setGatePosition(RobotConstants.Teleop.FEED);
    }

    /**
     * Closes gate servo (stows gate).
     */
    public void closeGate() {
        setGatePosition(RobotConstants.Teleop.STOW_FEEDER);
    }

    // Compatibility methods for feed / reset
    public void feedShoot() {
        openGate();
    }

    public void resetFeed() {
        closeGate();
    }

    public Motor getShooterMotor() {
        return shooterMotor;
    }

    public Servo getGate() {
        return gate;
    }

    private void updateTelemetry() {
        if (telemetry != null) {
            telemetry.addData("Shooter Target Speed", "%.2f (%.0f%%)", getTargetSpeed(), getTargetSpeed() * 100);
            telemetry.addData("Shooter Motor Power", "%.2f", getSpeed());
            if (gate != null) {
                telemetry.addData("Gate Position", "%.2f", gate.getPosition());
            }
        }
    }
}
