package org.firstinspires.ftc.teamcode.Commands.ChassisCommands;

import com.seattlesolvers.solverslib.command.CommandBase;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;

import org.firstinspires.ftc.teamcode.Subsystems.ChassisSubsystem;

/**
 * Default drive command for tele-op providing field-oriented control
 * of the chassis using standard gamepad joystick inputs.
 */
public class FieldDefaultCommand extends CommandBase {
    @SuppressWarnings({"PMD.UnusedPrivateField", "PMD.SingularField"})
    ChassisSubsystem chassisSubsystem;
    GamepadEx gamepadEx;

    /**
     *
     * @param chassisSubsystem drive subsystem
     * @param gamepadEx control pad
     */

    public FieldDefaultCommand(ChassisSubsystem chassisSubsystem, GamepadEx gamepadEx){
        this.chassisSubsystem = chassisSubsystem;
        this.gamepadEx = gamepadEx;
        addRequirements(chassisSubsystem);
    }

    @Override
    public void execute() {
        super.execute();
        chassisSubsystem.fieldOriented(
                -gamepadEx.getLeftX(),
                -gamepadEx.getLeftY(),
                -gamepadEx.getRightX());
    }


}
