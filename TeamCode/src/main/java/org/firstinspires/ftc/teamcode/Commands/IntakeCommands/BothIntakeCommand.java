package org.firstinspires.ftc.teamcode.Commands.IntakeCommands;

import com.seattlesolvers.solverslib.command.CommandBase;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;

/**
 * Command that activates both front (top) and back (bottom) intake motors.
 */
public class BothIntakeCommand extends CommandBase {
    private final IntakeSubsystem intake;
    private final ShooterSubsystem shooter;

    public BothIntakeCommand(IntakeSubsystem intake, ShooterSubsystem shooter) {
        this.intake  = intake;
        this.shooter = shooter;
        addRequirements(intake);
    }

    public BothIntakeCommand(IntakeSubsystem intake) {
        this(intake, null);
    }

    @Override
    public void initialize() {
        super.initialize();
        intake.intakeBoth();
    }

    @Override
    public void execute() {
        super.execute();
        intake.intakeBoth();
        if (shooter != null && shooter.getTargetSpeed() == 0.0) {
            shooter.setShooterRawPower(-0.01);
        }
    }

    @Override
    public void end(boolean interrupted) {
        super.end(interrupted);
        intake.stopIntake();
        if (shooter != null && shooter.getTargetSpeed() == 0.0) {
            shooter.setShooterRawPower(0.0);
        }
    }
}
