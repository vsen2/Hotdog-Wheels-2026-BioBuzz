package org.firstinspires.ftc.teamcode.Testing;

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

@TeleOp(name = "everything should work or jack broke something", group = "TeleOp")
public class everythingShouldWork extends CommandOpMode {

    private ChassisSubsystem chassisSubsystem;
    private IntakeSubsystem intakeSubsystem;
    private ShooterSubsystem shooterSubsystem;
    private TurretSubsystem turretSubsystem;
    private LimeLightSubsystem limelightSubsystem;
    private GamepadEx driver;

    @Override
    public void initialize() {
        // Initialize Subsystems & Gamepad
        turretSubsystem    = new TurretSubsystem(hardwareMap);
        limelightSubsystem = new LimeLightSubsystem(hardwareMap);
        chassisSubsystem   = new ChassisSubsystem(hardwareMap);
        intakeSubsystem    = new IntakeSubsystem(hardwareMap);
        shooterSubsystem   = new ShooterSubsystem(hardwareMap, telemetry);
        driver             = new GamepadEx(gamepad1);

        // Set Default Chassis Command (Field-Oriented Drive with Y-button Slow Mode 60%)
        chassisSubsystem.setDefaultCommand(new RunCommand(() -> {
            double multiplier = gamepad1.y ? 0.5 : 1.0;
            double forward    = -driver.getLeftY() * multiplier;
            double strafe     = driver.getLeftX() * multiplier;
            double turn       = -driver.getRightX() * multiplier;
            chassisSubsystem.driveFieldOriented(forward, strafe, turn);
        }, chassisSubsystem));

        // Set Default Shooter Command (Continuously maintains target flywheel speed)
        shooterSubsystem.setDefaultCommand(new ShooterDefaultCommand(shooterSubsystem));

        // Set Default Turret Command (Auto-aims turret at AprilTag using Limelight)
        turretSubsystem.setDefaultCommand(new TurretDefaultCommand(turretSubsystem, limelightSubsystem));

        // Bind Reset Yaw (Field-Oriented Reset) to DPAD RIGHT
        driver.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT)
                .whenPressed(new InstantCommand(chassisSubsystem::resetYaw, chassisSubsystem));

        // Bind Intake to Button A (Run intake & 1% reverse shooter anti-jam while held)
        driver.getGamepadButton(GamepadKeys.Button.A)
                .whileHeld(new IntakeCommand(intakeSubsystem, shooterSubsystem));

        // Bind Spit to Button X (Run while held)
        driver.getGamepadButton(GamepadKeys.Button.X)
                .whileHeld(new SpitCommand(intakeSubsystem));

        // Bind Shooter Motor to Button B (Press B to toggle shooter ON / OFF)
        driver.getGamepadButton(GamepadKeys.Button.B)
                .whenPressed(new InstantCommand(() -> {
                    if (shooterSubsystem.getTargetSpeed() > 0.0) {
                        shooterSubsystem.stopShooter();
                    } else {
                        shooterSubsystem.setShooterMotor(0.85);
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
    }

    @Override
    public void run() {
        super.run();
        telemetry.addData("Drive Mode", gamepad1.y ? "slow" : "fast");
        telemetry.addData("Shooter Motors RPM", "Top: %.0f RPM | Bottom: %.0f RPM", shooterSubsystem.getRPM(), shooterSubsystem.getRPM2());
        telemetry.addData("Turret Servo Angle", "%.1f°", turretSubsystem.getAngle());
        telemetry.addData("Gate Servo State", "%s (Pos: %.2f)", 
                shooterSubsystem.isGateOpen() ? "OPEN" : "CLOSED",
                shooterSubsystem.getGatePosition());

        // Limelight Hardware Connection & AprilTag Detection Telemetry
        boolean isConnected = limelightSubsystem.isConnected();
        telemetry.addData("Limelight Hardware", isConnected ? "Connected" : "Disconnected");

        LLResult result = limelightSubsystem.getLimelightResult();
        if (isConnected && result != null && result.isValid()) {
            List<LLResultTypes.FiducialResult> aprilTags = result.getFiducialResults();
            if (!aprilTags.isEmpty()) {
                telemetry.addData("AprilTag Status", "Detected (ID: %d)", aprilTags.get(0).getFiducialId());
            } else {
                telemetry.addData("AprilTag Status", "Target Seen (No AprilTag)");
            }
        } else {
            telemetry.addData("AprilTag Status", isConnected ? "Searching..." : "Offline");
        }

        telemetry.update();
    }
}
