package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;

import org.firstinspires.ftc.teamcode.Subsystems.ChassisSubsystem;

@TeleOp(name = "robotCentric", group = "Testing")
public class RobotCentric extends CommandOpMode {

    private ChassisSubsystem chassisSubsystem;
    private GamepadEx driver;

    @Override
    public void initialize() {
        // Initialize Chassis Subsystem & Gamepad
        chassisSubsystem = new ChassisSubsystem(hardwareMap);
        driver           = new GamepadEx(gamepad1);

        // Set Default Chassis Command (Robot-Oriented Drive)
        chassisSubsystem.setDefaultCommand(new RunCommand(() -> {
            double forward = -driver.getLeftY();
            double strafe  = driver.getLeftX();
            double turn    = -driver.getRightX();
            chassisSubsystem.driveRobotOriented(forward, strafe, turn);
        }, chassisSubsystem));

        telemetry.addData("Status", "Robot-Centric Drive Initialized");
        telemetry.update();
    }
}
