package org.firstinspires.ftc.teamcode.Testing;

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

@TeleOp(name = "robotCentricDrive", group = "Testing")
public class RobotCentric extends CommandOpMode {

    private ChassisSubsystem chassisSubsystem;
    private IntakeSubsystem intakeSubsystem;
    private ShooterSubsystem shooterSubsystem;
    private TurretSubsystem turretSubsystem;
    private LimeLightSubsystem limelightSubsystem;
    private TurretDefaultCommand turretDefaultCommand;
    private GamepadEx driver;

    // Desired constant RPM setting for the shooter flywheels
    private static final double DESIRED_SHOOTER_RPM = 2200.0;

    @Override
    public void initialize() {
        // Initialize Subsystems & Gamepad
        turretSubsystem    = new TurretSubsystem(hardwareMap);
        limelightSubsystem = new LimeLightSubsystem(hardwareMap);
        chassisSubsystem   = new ChassisSubsystem(hardwareMap);
        intakeSubsystem    = new IntakeSubsystem(hardwareMap);
        shooterSubsystem   = new ShooterSubsystem(hardwareMap);
        driver             = new GamepadEx(gamepad1);

        // Set Default Chassis Command (robot centric drive mode)
        chassisSubsystem.setDefaultCommand(new RunCommand(() -> {
            double forward = -driver.getLeftY();
            double strafe  = driver.getLeftX();
            double turn    = -driver.getRightX();
            chassisSubsystem.driveRobotOriented(forward, strafe, turn);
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

        // Bind Front Intake Motor to Button A (Run front intake while held)
        driver.getGamepadButton(GamepadKeys.Button.A)
                .whileHeld(new FrontIntakeCommand(intakeSubsystem));

        // Bind Both Intake Motors to Left Trigger (Run front & back intake while held)
        new Trigger(() -> gamepad1.left_trigger > 0.2)
                .whileActiveOnce(new BothIntakeCommand(intakeSubsystem, shooterSubsystem));

        // Bind Shooter Toggle to Button B (Press B to toggle shooter ON/OFF using PF setpoint)
        driver.getGamepadButton(GamepadKeys.Button.B)
                .whenPressed(new InstantCommand(() -> {
                    if (shooterSubsystem.getTargetSpeed() > 0.0) {
                        shooterSubsystem.stopShooter();
                    } else {
                        shooterSubsystem.setShooterTargetRPM(DESIRED_SHOOTER_RPM);
                    }
                }, shooterSubsystem));

        // Bind Spit both intake motors to Button X (Run both in reverse while held)
        driver.getGamepadButton(GamepadKeys.Button.X)
                .whileHeld(new SpitCommand(intakeSubsystem));

        // Bind Gate Servo to Right Bumper (Open gate while held, closed when released / default)
        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER)
                .whileHeld(new InstantCommand(shooterSubsystem::openGate, shooterSubsystem))
                .whenReleased(new InstantCommand(shooterSubsystem::closeGate, shooterSubsystem));

        // Bind Center Turret to DPAD LEFT
        driver.getGamepadButton(GamepadKeys.Button.DPAD_LEFT)
                .whenPressed(new InstantCommand(turretSubsystem::center, turretSubsystem));

        telemetry.addData("Status", "Running everythingShouldWork OpMode");
        telemetry.update();
    }

    @Override
    public void run() {
        super.run();
        // Update standard Driver Station telemetry
        telemetry.addData("Team Colour", turretDefaultCommand.getAlliance());
        telemetry.addData("Drive Mode", gamepad1.y ? "slow" : "fast");
        telemetry.addData("Target Shooter RPM", "%.0f RPM", DESIRED_SHOOTER_RPM);
        telemetry.addData("Shooter RPM", "%.0f RPM", shooterSubsystem.getRPM());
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
