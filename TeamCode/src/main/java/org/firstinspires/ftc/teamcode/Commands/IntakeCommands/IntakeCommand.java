package org.firstinspires.ftc.teamcode.Commands.IntakeCommands;

import com.seattlesolvers.solverslib.command.CommandBase;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;
// OLD CODE NOT USED
/**
 * Command that activates both front and back intake mechanisms to pull game pieces in
 * and runs shooter in reverse at 1% speed (-0.01) if shooter is off.
 */
public class IntakeCommand extends CommandBase {
    private final IntakeSubsystem intake;
    private final ShooterSubsystem shooter;

    public IntakeCommand(IntakeSubsystem intake, ShooterSubsystem shooter) {
        this.intake  = intake;
        this.shooter = shooter;
        addRequirements(intake);
    }

    public IntakeCommand(IntakeSubsystem intake) {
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
        // If shooter is off (0.0), run flywheel in reverse at 1% power (-0.01) to prevent jamming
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
