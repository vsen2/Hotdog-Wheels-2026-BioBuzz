package org.firstinspires.ftc.teamcode.CompCode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.button.Trigger;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.Commands.IntakeCommands.BothIntakeCommand;
import org.firstinspires.ftc.teamcode.Commands.IntakeCommands.FrontIntakeCommand;
import org.firstinspires.ftc.teamcode.Commands.IntakeCommands.SpitCommand;
import org.firstinspires.ftc.teamcode.Commands.ShooterCommands.ShooterDefaultCommand;
import org.firstinspires.ftc.teamcode.Commands.TurretCommands.TurretDefaultCommand;
import org.firstinspires.ftc.teamcode.Subsystems.ChassisSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.LimeLightSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TurretSubsystem;

import java.util.List;

@TeleOp(name = "Blue TeleOp", group = "Comp Code")
public class BlueCode extends CommandOpMode {

    private ChassisSubsystem chassisSubsystem;
    private IntakeSubsystem intakeSubsystem;
    private ShooterSubsystem shooterSubsystem;
    private TurretSubsystem turretSubsystem;
    private LimeLightSubsystem limelightSubsystem;
    private TurretDefaultCommand turretDefaultCommand;
    private GamepadEx driver;


    @Override
    public void initialize() {
        // Initialize Subsystems & Gamepad
        turretSubsystem    = new TurretSubsystem(hardwareMap);
        limelightSubsystem = new LimeLightSubsystem(hardwareMap);
        chassisSubsystem   = new ChassisSubsystem(hardwareMap);
        intakeSubsystem    = new IntakeSubsystem(hardwareMap);
        shooterSubsystem   = new ShooterSubsystem(hardwareMap);
        driver             = new GamepadEx(gamepad1);

        // Set Default Chassis Command (Field-Oriented Drive with Y-button Slow Mode 50%)
        chassisSubsystem.setDefaultCommand(new RunCommand(() -> {
            double multiplier = gamepad1.y ? 0.5 : 1.0;
            double forward    = -driver.getLeftY() * multiplier;
            double strafe     = driver.getLeftX() * multiplier;
            double turn       = -driver.getRightX() * multiplier;
            chassisSubsystem.driveFieldOriented(forward, strafe, turn);
        }, chassisSubsystem));

        // Set Default Shooter Command (Continuously maintains target flywheel speed)
        shooterSubsystem.setDefaultCommand(new ShooterDefaultCommand(shooterSubsystem));

        // Set Default Turret Command (Auto-aims turret at BLUE alliance cluster)
        turretDefaultCommand = new TurretDefaultCommand(turretSubsystem, limelightSubsystem, TurretDefaultCommand.Alliance.BLUE);
        turretSubsystem.setDefaultCommand(turretDefaultCommand);

        // Bind Reset Yaw (Field-Oriented Reset) to DPAD RIGHT
        driver.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT)
                .whenPressed(new InstantCommand(chassisSubsystem::resetYaw, chassisSubsystem));

        // Bind Center Turret to DPAD LEFT
        driver.getGamepadButton(GamepadKeys.Button.DPAD_LEFT)
                .whenPressed(new InstantCommand(turretSubsystem::center, turretSubsystem));

        // Bind Increase Shooter Target Speed (+250 RPM) to RIGHT BUMPER
        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER)
                .whenPressed(new InstantCommand(() -> shooterSubsystem.increaseTargetRPM(250.0), shooterSubsystem));

        // Bind Decrease Shooter Target Speed (-250 RPM) to LEFT BUMPER
        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER)
                .whenPressed(new InstantCommand(() -> shooterSubsystem.decreaseTargetRPM(250.0), shooterSubsystem));

        // Bind Front Intake Motor to Button A (Run front intake only while held)
        driver.getGamepadButton(GamepadKeys.Button.A)
                .whileHeld(new FrontIntakeCommand(intakeSubsystem));

        // Bind Both Intake Motors to Left Trigger (Run front & back intake while held)
        new Trigger(() -> gamepad1.left_trigger > 0.2)
                .whileActiveOnce(new BothIntakeCommand(intakeSubsystem, shooterSubsystem));

        // Bind Shooter Toggle to Button B (Press B to toggle shooter ON/OFF)
        driver.getGamepadButton(GamepadKeys.Button.B)
                .whenPressed(new InstantCommand(shooterSubsystem::toggleShooter, shooterSubsystem));

        // Bind Spit both intake motors to Button X (Run both in reverse while held)
        driver.getGamepadButton(GamepadKeys.Button.X)
                .whileHeld(new SpitCommand(intakeSubsystem));

        telemetry.addData("Status", "Running Blue TeleOp");
        telemetry.update();
    }

    @Override
    public void run() {
        super.run();
        // Update standard Driver Station telemetry
        telemetry.addData("Team Colour", turretDefaultCommand.getAlliance());
        telemetry.addData("Drive Mode", gamepad1.y ? "slow" : "fast");
        telemetry.addData("Target Shooter RPM", "%.0f RPM", shooterSubsystem.getTargetRPM());
        telemetry.addData("Shooter Top RPM", "%.0f RPM", shooterSubsystem.getRPM());
        telemetry.addData("Shooter Bottom RPM", "%.0f RPM", shooterSubsystem.getRPM2());
        telemetry.addData("Turret Angle", "%.1f°", turretSubsystem.getAngle());
        telemetry.addData("Gate", "%s", shooterSubsystem.isGateOpen() ? "OPEN" : "CLOSED");

        // Limelight Hardware Connection & AprilTag Detection Telemetry
        boolean isConnected = limelightSubsystem.isConnected();
        telemetry.addData("Limelight Hardware", isConnected ? "Connected" : "Disconnected");

        LLResult result = limelightSubsystem.getLimelightResult();
        if (isConnected && result != null && result.isValid()) {
            List<LLResultTypes.FiducialResult> aprilTags = result.getFiducialResults();
            if (!aprilTags.isEmpty()) {
                telemetry.addData("AprilTag Status", "Detected (ID: %d) ", aprilTags.get(0).getFiducialId());
            } else {
                telemetry.addData("AprilTag Status", "Target Seen (No AprilTag) ");
            }
        } else {
            telemetry.addData("AprilTag Status", isConnected ? "Searching... " : "Offline ");
        }

        telemetry.update();
    }
}
