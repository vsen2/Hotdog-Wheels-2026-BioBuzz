package org.firstinspires.ftc.teamcode.Commands.IntakeCommands;

import com.seattlesolvers.solverslib.command.CommandBase;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;

/**
 * Command that activates ONLY the front (top) intake motor and side servos.
 */
public class FrontIntakeCommand extends CommandBase {
    private final IntakeSubsystem intake;

    public FrontIntakeCommand(IntakeSubsystem intake) {
        this.intake = intake;
        addRequirements(intake);
    }

    @Override
    public void initialize() {
        super.initialize();
        intake.intakeFront();
    }

    @Override
    public void execute() {
        super.execute();
        intake.intakeFront();
    }

    @Override
    public void end(boolean interrupted) {
        super.end(interrupted);
        intake.stopIntakeFront();
    }
}
