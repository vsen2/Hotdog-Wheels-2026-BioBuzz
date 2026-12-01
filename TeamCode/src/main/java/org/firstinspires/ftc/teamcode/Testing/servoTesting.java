package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import java.util.Locale;

@TeleOp(name = "Servo Testing", group = "Testing")
public class servoTesting extends OpMode {

    private Servo servo;
    private double position = 0.5; // Start at center position (0.5)

    // goBILDA 300 Torque Servo total rotation range (300 degrees)
    private static final double MAX_DEGREES = 300.0;

    @Override
    public void init() {
        try {
            servo = hardwareMap.get(Servo.class, "servo");
            servo.setPosition(position);
        } catch (Exception e) {
            telemetry.addData("Warning", "Could not find servo named 'servo' in driver station config!");
        }

        telemetry.addData("Status", "Servo Testing Initialized");
        telemetry.addData("Controls", "Use Left & Right triggers on Gamepad 1 to move servo");
        telemetry.update();
    }

    @Override
    public void loop() {
        if (servo == null) {
            try {
                servo = hardwareMap.get(Servo.class, "servo");
            } catch (Exception ignored) {
                telemetry.addData("Error", "Servo 'servo' not configured on Robot Controller!");
                telemetry.update();
                return;
            }
        }

        // Left and Right triggers incrementally adjust servo position
        double leftTrigger  = gamepad1.left_trigger;
        double rightTrigger = gamepad1.right_trigger;

        double delta = (rightTrigger - leftTrigger) * 0.01;
        position = Math.max(0.0, Math.min(1.0, position + delta));

        servo.setPosition(position);

        // Display real-time telemetry on Driver Station
        double currentDegrees = position * MAX_DEGREES;
        telemetry.addData("--- goBILDA 300° Servo Test ---", "");
        telemetry.addData("Servo Position (0.00 - 1.00)", "%.3f", position);
        telemetry.addData("Calculated Angle (0° - 300°)", String.format(Locale.ROOT, "%.1f°", currentDegrees));
        telemetry.addData("Left Trigger", "%.2f", leftTrigger);
        telemetry.addData("Right Trigger", "%.2f", rightTrigger);
        telemetry.update();
    }
}
