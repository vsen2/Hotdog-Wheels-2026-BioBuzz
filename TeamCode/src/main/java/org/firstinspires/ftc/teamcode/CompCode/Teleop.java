package org.firstinspires.ftc.teamcode.Testing;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.Commands.IntakeCommands.IntakeCommand;
import org.firstinspires.ftc.teamcode.Commands.IntakeCommands.SpitCommand;
import org.firstinspires.ftc.teamcode.Commands.ShooterCommands.ShooterDefaultCommand;
import org.firstinspires.ftc.teamcode.Commands.TurretCommands.TurretDefaultCommand;
import org.firstinspires.ftc.teamcode.Subsystems.ChassisSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.LimeLightSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TurretSubsystem;

import java.util.List;

@TeleOp(name = "TeleOp1", group = "TeleOp")
public class Teleop extends CommandOpMode {

    private ChassisSubsystem chassisSubsystem;
    private IntakeSubsystem intakeSubsystem;
    private ShooterSubsystem shooterSubsystem;
    private TurretSubsystem turretSubsystem;
    private LimeLightSubsystem limelightSubsystem;
    private TurretDefaultCommand turretDefaultCommand;
    private GamepadEx driver;
    private TelemetryManager telemetryM;

    // Desired constant RPM setting for the shooter flywheels
    private static final double DESIRED_SHOOTER_RPM = 2200.0;

    @Override
    public void initialize() {
        // Initialize Panels Telemetry, Subsystems & Gamepad
        telemetryM         = PanelsTelemetry.INSTANCE.getTelemetry();
        turretSubsystem    = new TurretSubsystem(hardwareMap);
        limelightSubsystem = new LimeLightSubsystem(hardwareMap);
        chassisSubsystem   = new ChassisSubsystem(hardwareMap);
        intakeSubsystem    = new IntakeSubsystem(hardwareMap);
        shooterSubsystem   = new ShooterSubsystem(hardwareMap, telemetry);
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

        // Set Default Turret Command (Auto-aims turret at alliance cluster middle using Limelight)
        turretDefaultCommand = new TurretDefaultCommand(turretSubsystem, limelightSubsystem, TurretDefaultCommand.Alliance.BLUE);
        turretSubsystem.setDefaultCommand(turretDefaultCommand);

        // Bind Reset Yaw (Field-Oriented Reset) to DPAD RIGHT
        driver.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT)
                .whenPressed(new InstantCommand(chassisSubsystem::resetYaw, chassisSubsystem));

        // Bind Toggle Alliance (BLUE <-> RED Cluster Target) to DPAD UP
        driver.getGamepadButton(GamepadKeys.Button.DPAD_UP)
                .whenPressed(new InstantCommand(() -> {
                    if (turretDefaultCommand.getAlliance() == TurretDefaultCommand.Alliance.BLUE) {
                        turretDefaultCommand.setAlliance(TurretDefaultCommand.Alliance.RED);
                    } else {
                        turretDefaultCommand.setAlliance(TurretDefaultCommand.Alliance.BLUE);
                    }
                }));

        // Bind Intake to Left Bumper (Run intake & 1% reverse shooter anti-jam while held)
        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER)
                .whileHeld(new IntakeCommand(intakeSubsystem, shooterSubsystem));

        // Bind Spit to Button X (Run while held)
        driver.getGamepadButton(GamepadKeys.Button.X)
                .whileHeld(new SpitCommand(intakeSubsystem));

        // Bind Shooter Motor to Button A (Press A to toggle shooter at 3500 RPM)
        driver.getGamepadButton(GamepadKeys.Button.A)
                .whenPressed(new InstantCommand(() -> {
                    if (shooterSubsystem.getTargetSpeed() > 0.0) {
                        shooterSubsystem.stopShooter();
                    } else {
                        shooterSubsystem.setShooterTargetRPM(3500.0);
                    }
                }, shooterSubsystem));

        // Bind Shooter Motor to Button B (Press B to toggle shooter at 2000 RPM)
        driver.getGamepadButton(GamepadKeys.Button.B)
                .whenPressed(new InstantCommand(() -> {
                    if (shooterSubsystem.getTargetSpeed() > 0.0) {
                        shooterSubsystem.stopShooter();
                    } else {
                        shooterSubsystem.setShooterTargetRPM(2000.0);
                    }
                }, shooterSubsystem));

        // Bind Gate Servo to Right Bumper (Open gate while held, closed when released / default)
        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER)
                .whileHeld(new InstantCommand(shooterSubsystem::openGate, shooterSubsystem))
                .whenReleased(new InstantCommand(shooterSubsystem::closeGate, shooterSubsystem));

        // Bind Center Turret to DPAD LEFT
        driver.getGamepadButton(GamepadKeys.Button.DPAD_LEFT)
                .whenPressed(new InstantCommand(turretSubsystem::center, turretSubsystem));

        telemetry.addData("Status", "Running everythingShouldWork OpMode");
        telemetry.update();
        telemetryM.addData("Status", "Running everythingShouldWork OpMode");
        telemetryM.update(telemetry);
    }

    @Override
    public void run() {
        super.run();
        // Update both standard Driver Station telemetry and Panels dashboard
        telemetry.addData("Team Colour", turretDefaultCommand.getAlliance());
        telemetry.addData("Drive Mode", gamepad1.y ? "slow" : "fast");
        telemetry.addData("Target Shooter RPM", "%.0f RPM", DESIRED_SHOOTER_RPM);
        telemetry.addData("Shooter Top RPM", "%.0f RPM", shooterSubsystem.getRPM());
        telemetry.addData("Shooter Bottom RPM", "%.0f RPM", shooterSubsystem.getRPM2());
        telemetry.addData("Intake Front RPM", "%.0f RPM", intakeSubsystem.getRPM());
        telemetry.addData("Intake Back RPM", "%.0f RPM", shooterSubsystem.getIntakeBackRPM());
        telemetry.addData("Turret Servo Angle", "%.1f°", turretSubsystem.getAngle());
        telemetry.addData("Gate Servo State", "%s", shooterSubsystem.isGateOpen() ? "OPEN" : "CLOSED");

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

        // Also update Panels dashboard
        telemetryM.addData("Team Colour", turretDefaultCommand.getAlliance());
        telemetryM.addData("Drive Mode", gamepad1.y ? "slow" : "fast");
        telemetryM.addData("Target Shooter RPM", DESIRED_SHOOTER_RPM);
        telemetryM.addData("Shooter Top RPM", shooterSubsystem.getRPM());
        telemetryM.addData("Shooter Bottom RPM", shooterSubsystem.getRPM2());
        telemetryM.addData("Turret Servo Angle", turretSubsystem.getAngle());
        telemetryM.addData("Gate Servo State", shooterSubsystem.isGateOpen() ? "OPEN" : "CLOSED");
        telemetryM.addData("Limelight Hardware", isConnected ? "Connected" : "Disconnected");
        telemetryM.update(telemetry);
    }
}
