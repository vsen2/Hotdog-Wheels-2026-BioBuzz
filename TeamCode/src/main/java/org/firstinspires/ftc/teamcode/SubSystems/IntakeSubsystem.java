package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import org.firstinspires.ftc.teamcode.RobotConstants;

public class IntakeSubsystem extends SubsystemBase {
    private final Motor intakeMotorFront;

    public IntakeSubsystem(HardwareMap hardwareMap) {
        intakeMotorFront = new Motor(hardwareMap, RobotConstants.Hardware.INTAKE_MOTOR_FRONT);
        intakeMotorFront.setInverted(true);
    }

    public void intake() {
        intakeMotorFront.set(RobotConstants.Teleop.INTAKE_SPEED);
    }

    public void spit() {
        intakeMotorFront.set(RobotConstants.Teleop.SPIT_SPEED);
    }

    public void stopIntake() {
        intakeMotorFront.set(0);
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

    public Motor getIntakeMotorFront() {
        return intakeMotorFront;
    }
}
