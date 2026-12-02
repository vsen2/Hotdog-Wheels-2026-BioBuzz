package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.Commands.IntakeCommands.IntakeCommand;
import org.firstinspires.ftc.teamcode.Commands.IntakeCommands.SpitCommand;
import org.firstinspires.ftc.teamcode.Commands.ShooterCommands.ShooterDefaultCommand;
import org.firstinspires.ftc.teamcode.Subsystems.ChassisSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TurretSubsystem;

@TeleOp(name = "everything should work or jack broke something", group = "TeleOp")
public class everythingShouldWork extends CommandOpMode {

    private ChassisSubsystem chassisSubsystem;
    private IntakeSubsystem intakeSubsystem;
    private ShooterSubsystem shooterSubsystem;
    private TurretSubsystem turretSubsystem;
    private GamepadEx driver;

    @Override
    public void initialize() {
        // Initialize Subsystems & Gamepad
        turretSubsystem = new TurretSubsystem(hardwareMap);
        chassisSubsystem = new ChassisSubsystem(hardwareMap);
        intakeSubsystem = new IntakeSubsystem(hardwareMap);
        shooterSubsystem = new ShooterSubsystem(hardwareMap, telemetry);
        driver = new GamepadEx(gamepad1);

        // Set Default Chassis Command (Field-Oriented Drive)
        chassisSubsystem.setDefaultCommand(new RunCommand(() -> {
            double forward = -driver.getLeftY();
            double strafe  = driver.getLeftX();
            double turn    = driver.getRightX();
            chassisSubsystem.driveFieldOriented(forward, strafe, turn);
        }, chassisSubsystem));

        // Set Default Shooter Command (Continuously maintains target flywheel speed)
        shooterSubsystem.setDefaultCommand(new ShooterDefaultCommand(shooterSubsystem));

        // Bind Reset Yaw to DPAD DOWN
        driver.getGamepadButton(GamepadKeys.Button.DPAD_DOWN)
                .whenPressed(new InstantCommand(chassisSubsystem::resetYaw, chassisSubsystem));

        // Bind Intake to Button A (Run while held)
        driver.getGamepadButton(GamepadKeys.Button.A)
                .whileHeld(new IntakeCommand(intakeSubsystem));

        // Bind Spit to Button X (Run while held)
        driver.getGamepadButton(GamepadKeys.Button.X)
                .whileHeld(new SpitCommand(intakeSubsystem));

        // Bind Shooter Motor to Button B (Spins shooter motor at 1.0 while held, stops when released)
        driver.getGamepadButton(GamepadKeys.Button.B)
                .whileHeld(new RunCommand(() -> shooterSubsystem.setShooterMotor(1.0), shooterSubsystem))
                .whenReleased(new InstantCommand(() -> shooterSubsystem.setShooterMotor(0.0), shooterSubsystem));

        // Bind Gate Servo to Right Bumper (Open gate while held, closed when released / default)
        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER)
                .whileHeld(new InstantCommand(shooterSubsystem::openGate, shooterSubsystem))
                .whenReleased(new InstantCommand(shooterSubsystem::closeGate, shooterSubsystem));

        // Set Default Turret Command (Triggers incrementally rotate turret; stays in place when released)
        turretSubsystem.setDefaultCommand(new RunCommand(() -> {
            double leftTrigger  = driver.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER);
            double rightTrigger = driver.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER);
            double turretSpeed  = 12.0; // Increase this number to make the turret rotate faster
            double delta        = (rightTrigger - leftTrigger) * turretSpeed;
            turretSubsystem.setAngle(turretSubsystem.getAngle() + delta);
        }, turretSubsystem));

        // Bind Center Turret to DPAD LEFT
        driver.getGamepadButton(GamepadKeys.Button.DPAD_LEFT)
                .whenPressed(new InstantCommand(turretSubsystem::center, turretSubsystem));

        telemetry.addData("Status", "Running DriveIntakeShooter OpMode");
        telemetry.update();
    }

    @Override
    public void run() {
        super.run();
        telemetry.addData("Turret Servo Angle", "%.1f°", turretSubsystem.getAngle());
        telemetry.addData("Gate Servo State", "%s (Pos: %.2f)", 
                shooterSubsystem.isGateOpen() ? "OPEN 🟢" : "CLOSED 🔴", 
                shooterSubsystem.getGatePosition());
        telemetry.update();
    }
}
