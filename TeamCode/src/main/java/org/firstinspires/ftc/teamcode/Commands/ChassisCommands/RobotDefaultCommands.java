package org.firstinspires.ftc.teamcode.Commands.ChassisCommands;

import com.seattlesolvers.solverslib.command.CommandBase;

import org.firstinspires.ftc.teamcode.Subsystems.ChassisSubsystem;

/**
 * Default idle chassis command for tele-op.
 */
public class RobotDefaultCommands extends CommandBase {
    @SuppressWarnings({"PMD.UnusedPrivateField", "PMD.SingularField"})
    ChassisSubsystem chassisSubsystem;

    /**
     *
     * @param chassisSubsystem drive subsystem
     */

    public RobotDefaultCommands(ChassisSubsystem chassisSubsystem){
        this.chassisSubsystem = chassisSubsystem;
        addRequirements(chassisSubsystem);
    }

    @Override
    public void execute() {
        super.execute();
    }


}
