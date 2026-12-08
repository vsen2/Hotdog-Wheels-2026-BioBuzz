package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.Subsystems.TurretSubsystem;

import java.util.Locale;

@TeleOp(name = "Servo Testing", group = "Testing")
public class servoTesting extends OpMode {

    private TurretSubsystem turretSubsystem;

    @Override
    public void init() {
        try {
            turretSubsystem = new TurretSubsystem(hardwareMap);
        } catch (Exception e) {
            telemetry.addData("Warning", "Error initializing TurretSubsystem!");
        }

        telemetry.addData("Status", "Turret Servo Testing Initialized");
        telemetry.addData("Controls", "Use Left & Right Triggers on Gamepad 1 to rotate turret");
        telemetry.update();
    }

    @Override
    public void loop() {
        if (turretSubsystem == null) {
            try {
                turretSubsystem = new TurretSubsystem(hardwareMap);
            } catch (Exception e) {
                telemetry.addData("Error", "Could not load TurretSubsystem!");
                telemetry.update();
                return;
            }
        }

        // Left and Right triggers incrementally rotate the TurretSubsystem
        double leftTrigger  = gamepad1.left_trigger;
        double rightTrigger = gamepad1.right_trigger;

        double speedRate = 12.0; // Degrees per tick
        double delta     = (rightTrigger - leftTrigger) * speedRate;

        turretSubsystem.setAngle(turretSubsystem.getAngle() + delta);

        // Display real-time telemetry on Driver Station
        telemetry.addData("--- Turret Subsystem Test ---", "");
        telemetry.addData("Turret Angle", String.format(Locale.ROOT, "%.1f°", turretSubsystem.getAngle()));
        telemetry.addData("Left Trigger", "%.2f", leftTrigger);
        telemetry.addData("Right Trigger", "%.2f", rightTrigger);
        telemetry.update();
    }
}
