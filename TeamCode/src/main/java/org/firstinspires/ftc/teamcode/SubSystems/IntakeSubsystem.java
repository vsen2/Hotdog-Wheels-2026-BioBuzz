package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import org.firstinspires.ftc.teamcode.RobotConstants;

public class IntakeSubsystem extends SubsystemBase {
    private final Motor intakeMotorFront; // Front (top) intake motor
    private final Motor intakeMotorBack;  // Back (bottom) intake motor
    private CRServo intakeRight;
    private CRServo intakeLeft;

    public IntakeSubsystem(HardwareMap hardwareMap) {
        intakeMotorFront = new Motor(hardwareMap, RobotConstants.Hardware.INTAKE_MOTOR_FRONT);
        intakeMotorBack = new Motor(hardwareMap, RobotConstants.Hardware.INTAKE_MOTOR_BACK);
        intakeMotorFront.setInverted(true);

        intakeRight = hardwareMap.get(CRServo.class, RobotConstants.Hardware.INTAKE_SERVO_RIGHT);
        intakeLeft = hardwareMap.get(CRServo.class, RobotConstants.Hardware.INTAKE_SERVO_LEFT);
        intakeLeft.setDirection(CRServo.Direction.REVERSE); // Reverse right intake servo
    }

    /**
     * Spins only the front (top) intake motor forward.
     */
    public void intakeFront() {
        if (intakeMotorFront != null) {
            intakeMotorFront.set(RobotConstants.Teleop.INTAKE_SPEED);
            if (intakeRight != null) intakeRight.setPower(1.0);
            if (intakeLeft != null) intakeLeft.setPower(1.0);
        }
    }

    /**
     * Spins only the back (bottom) intake motor forward.
     */
    public void intakeBack() {
        if (intakeMotorBack != null) {
            intakeMotorBack.set(RobotConstants.Teleop.INTAKE_SPEED);
        }
    }

    /**
     * Spins BOTH front and back intake motors + side intake CRServos forward.
     */
    public void intakeBoth() {
        intakeFront();
        intakeBack();
        if (intakeRight != null) intakeRight.setPower(1.0);
        if (intakeLeft != null) intakeLeft.setPower(1.0);
    }

    /**
     * Alias for intakeBoth().
     */
    public void intake() {
        intakeBoth();
    }

    /**
     * Spins both intake motors + side intake CRServos in reverse (spit).
     */
    public void spitBoth() {
        if (intakeMotorFront != null) {
            intakeMotorFront.set(RobotConstants.Teleop.SPIT_SPEED);
        }
        if (intakeMotorBack != null) {
            intakeMotorBack.set(RobotConstants.Teleop.SPIT_SPEED);
        }
        if (intakeRight != null) intakeRight.setPower(-1.0);
        if (intakeLeft != null) intakeLeft.setPower(-1.0);
    }

    /**
     * Alias for spitBoth().
     */
    public void spit() {
        spitBoth();
    }

    /**
     * Stops front intake motor and side servos.
     */
    public void stopIntakeFront() {
        if (intakeMotorFront != null) {
            intakeMotorFront.set(0);
        }
        if (intakeRight != null) intakeRight.setPower(0.0);
        if (intakeLeft != null) intakeLeft.setPower(0.0);
    }

    /**
     * Stops back intake motor.
     */
    public void stopIntakeBack() {
        if (intakeMotorBack != null) {
            intakeMotorBack.set(0);
        }
    }

    /**
     * Stops all intake motors and side intake CRServos.
     */
    public void stopIntake() {
        stopIntakeFront();
        stopIntakeBack();
        if (intakeRight != null) intakeRight.setPower(0.0);
        if (intakeLeft != null) intakeLeft.setPower(0.0);
    }

    /**
     * Calculates actual RPM for the front intake motor from encoder velocity.
     */
    public double getRPM() {
        if (intakeMotorFront != null) {
            double ticksPerSec = intakeMotorFront.getCorrectedVelocity();
            double cpr = 28.0; // goBILDA motor encoder CPR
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
            double cpr = 28.0; // goBILDA motor encoder CPR
            return Math.abs((ticksPerSec * 60.0) / cpr);
        }
        return 0.0;
    }

    public Motor getIntakeMotorFront() {
        return intakeMotorFront;
    }

    public Motor getIntakeMotorBack() {
        return intakeMotorBack;
    }

    public CRServo getIntakeRight() {
        return intakeRight;
    }

    public CRServo getIntakeLeft() {
        return intakeLeft;
    }
}
