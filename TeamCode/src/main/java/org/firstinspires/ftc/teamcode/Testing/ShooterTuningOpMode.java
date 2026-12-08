package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;

@TeleOp(name = "Shooter PIDF Tuning", group = "Testing")
public class ShooterTuningOpMode extends CommandOpMode {
    private ShooterSubsystem shooter;

    private double p = 10.0;
    private double i = 3.0;
    private double d = 0.0;
    private double f = 11.7;

    private double targetSpeed = 0.8; // 80% speed test

    @Override
    public void initialize() {
        shooter = new ShooterSubsystem(hardwareMap, telemetry);
        shooter.setPIDF(p, i, d, f);

        telemetry.addData("Status", "Shooter PIDF Tuning Initialized");
        telemetry.update();
    }

    @Override
    public void run() {
        super.run();

        // Tune P and F live using Gamepad 1 DPAD
        if (gamepad1.dpad_up)    { p += 0.5; shooter.setPIDF(p, i, d, f); }
        if (gamepad1.dpad_down)  { p = Math.max(0, p - 0.5); shooter.setPIDF(p, i, d, f); }
        if (gamepad1.dpad_right) { f += 0.5; shooter.setPIDF(p, i, d, f); }
        if (gamepad1.dpad_left)  { f = Math.max(0, f - 0.5); shooter.setPIDF(p, i, d, f); }

        // A = Run Shooter | B = Stop Shooter
        if (gamepad1.a) {
            shooter.setShooterMotor(targetSpeed);
        } else if (gamepad1.b) {
            shooter.stopShooter();
        }

        telemetry.addData("--- Shooter PIDF Tuning ---", "");
        telemetry.addData("Target Test Speed", "%.0f%%", targetSpeed * 100);
        telemetry.addData("Motor 1 Actual RPM", "%.0f RPM", shooter.getRPM());
        telemetry.addData("Motor 2 Actual RPM", "%.0f RPM", shooter.getRPM2());
        telemetry.addData("P Gain (DPAD Up/Down)", "%.2f", p);
        telemetry.addData("F Gain (DPAD Right/Left)", "%.2f", f);
        telemetry.addData("Controls", "A = Run Shooter | B = Stop Shooter");
        telemetry.update();
    }
}
