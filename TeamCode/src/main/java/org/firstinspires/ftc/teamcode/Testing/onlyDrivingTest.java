package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.Subsystems.ChassisSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TurretSubsystem;

@TeleOp(name = "Drive Test 2", group = "TeleOp")
public class onlyDrivingTest extends CommandOpMode {

    private ChassisSubsystem chassisSubsystem;
    private TurretSubsystem turretSubsystem;
    private GamepadEx driver;

    @Override
    public void initialize() {
        // Initialize Subsystems & Gamepad
        chassisSubsystem = new ChassisSubsystem(hardwareMap);
        turretSubsystem  = new TurretSubsystem(hardwareMap);
        driver           = new GamepadEx(gamepad1);

        // Set Default Chassis Command (Field-Oriented Drive)
        chassisSubsystem.setDefaultCommand(new RunCommand(() -> {
            double forward = -driver.getLeftY();
            double strafe  = driver.getLeftX();
            double turn    = driver.getRightX();
            chassisSubsystem.driveFieldOriented(forward, strafe, turn);
        }, chassisSubsystem));

        // Set Default Turret Command (Triggers incrementally rotate turret; stays in place when released)
        turretSubsystem.setDefaultCommand(new RunCommand(() -> {
            double leftTrigger  = driver.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER);
            double rightTrigger = driver.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER);
            double turretSpeed  = 12.0; // Increase this number to make the turret rotate faster
            double delta        = (rightTrigger - leftTrigger) * turretSpeed;
            turretSubsystem.setAngle(turretSubsystem.getAngle() + delta);
        }, turretSubsystem));

        // Bind Reset Yaw (Field-Oriented Reset) to DPAD RIGHT
        driver.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT)
                .whenPressed(new InstantCommand(chassisSubsystem::resetYaw, chassisSubsystem));

        // Bind Center Turret to DPAD LEFT
        driver.getGamepadButton(GamepadKeys.Button.DPAD_LEFT)
                .whenPressed(new InstantCommand(turretSubsystem::center, turretSubsystem));

        telemetry.addData("Status", "Drive Test 2 Initialized");
        telemetry.update();
    }

    @Override
    public void run() {
        super.run();
        telemetry.addData("Turret Servo Angle", "%.1f°", turretSubsystem.getAngle());
        telemetry.update();
    }
}
