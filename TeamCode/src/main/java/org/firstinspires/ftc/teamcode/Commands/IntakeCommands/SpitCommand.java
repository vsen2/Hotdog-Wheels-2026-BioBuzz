package org.firstinspires.ftc.teamcode.Commands.IntakeCommands;

import com.seattlesolvers.solverslib.command.CommandBase;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;

/**
 * Command that reverses both front and back intake mechanisms to eject/spit out game pieces.
 */
public class SpitCommand extends CommandBase {
    private final IntakeSubsystem intake;

    public SpitCommand(IntakeSubsystem intake) {
        this.intake = intake;
        addRequirements(intake);
    }

    @Override
    public void initialize() {
        super.initialize();
        intake.spitBoth();
    }

    @Override
    public void execute() {
        super.execute();
        intake.spitBoth();
    }

    @Override
    public void end(boolean interrupted) {
        super.end(interrupted);
        intake.stopIntake();
    }
}
