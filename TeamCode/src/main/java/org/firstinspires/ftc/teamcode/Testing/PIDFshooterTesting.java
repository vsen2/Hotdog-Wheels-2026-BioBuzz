package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@TeleOp(name = "PIDF shooter testing", group = "Testing")
public class PIDFshooterTesting extends OpMode {

    public DcMotorEx shooterMotor;
    public DcMotorEx shooterMotor2;
    
    // Target speeds in RPM
    public double highRPM = 3500;
    public double lowRPM = 2000;
    public double curTargetRPM = 0.0; // Start OFF by default (0 RPM)

    // Button state tracking to prevent rapid toggling
    private boolean buttonAPressedLast = false;
    private boolean buttonBPressedLast = false;

    // F cannot be 0 if you expect the motor to move in RUN_USING_ENCODER! 
    // F acts as the baseline power.
    public double F = 12.0; 
    public double P = 10.0;
    public double I = 3.0;
    public double D = 0.0;

    // Step size tuning granularity ({10.0, 1.0, 0.1, 0.01, 0.001})
    private final double[] stepSizes = {10.0, 1.0, 0.1, 0.01, 0.001};
    private int stepIndex = 2; // Default to 0.1
    private boolean bumperPressedLast = false;

    @Override
    public void init() {
        telemetry.setMsTransmissionInterval(50);

        try {
            shooterMotor = hardwareMap.get(DcMotorEx.class, "shooterTop");
            shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            // Must power them explicitly!
            shooterMotor.setPower(1.0); 
        } catch (Exception ignored) {}

        try {
            shooterMotor2 = hardwareMap.get(DcMotorEx.class, "shooterBottom");
            shooterMotor2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            // Must power them explicitly!
            shooterMotor2.setPower(1.0);
        } catch (Exception ignored) {}

        telemetry.addData("Status", "PIDF Testing Initialized");
        telemetry.update();
    }

    @Override
    public void loop() {
        double currentStep = stepSizes[stepIndex];

        // Cycle step size with bumpers
        if (gamepad1.right_bumper && !bumperPressedLast) {
            stepIndex = Math.min(stepSizes.length - 1, stepIndex + 1);
            bumperPressedLast = true;
        } else if (gamepad1.left_bumper && !bumperPressedLast) {
            stepIndex = Math.max(0, stepIndex - 1);
            bumperPressedLast = true;
        } else if (!gamepad1.right_bumper && !gamepad1.left_bumper) {
            bumperPressedLast = false;
        }

        // Tune P and F live using Gamepad 1 DPAD with active step size
        if (gamepad1.dpad_up)    { P += currentStep; }
        if (gamepad1.dpad_down)  { P = Math.max(0, P - currentStep); }
        if (gamepad1.dpad_right) { F += currentStep; }
        if (gamepad1.dpad_left)  { F = Math.max(0, F - currentStep); }

        // Button A Toggle = 3500 RPM (ON/OFF)
        if (gamepad1.a && !buttonAPressedLast) {
            if (curTargetRPM == highRPM) {
                curTargetRPM = 0.0; // Turn OFF
            } else {
                curTargetRPM = highRPM; // Turn ON
            }
            buttonAPressedLast = true;
        } else if (!gamepad1.a) {
            buttonAPressedLast = false;
        }

        // Button B Toggle = 2000 RPM (ON/OFF)
        if (gamepad1.b && !buttonBPressedLast) {
            if (curTargetRPM == lowRPM) {
                curTargetRPM = 0.0; // Turn OFF
            } else {
                curTargetRPM = lowRPM; // Turn ON
            }
            buttonBPressedLast = true;
        } else if (!gamepad1.b) {
            buttonBPressedLast = false;
        }

        // Convert target RPM to encoder ticks per second (goBILDA 28 CPR)
        double targetVelocityTicksPerSec = (curTargetRPM * 28.0) / 60.0;

        // Apply PIDF coefficients to BOTH motors simultaneously
        PIDFCoefficients pidf = new PIDFCoefficients(P, I, D, F);
        if (shooterMotor != null) {
            shooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidf);
            shooterMotor.setVelocity(targetVelocityTicksPerSec);
        }
        if (shooterMotor2 != null) {
            shooterMotor2.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidf);
            shooterMotor2.setVelocity(targetVelocityTicksPerSec);
        }

        // Calculate average velocity, error, and RPM across both motors
        double m1Vel = shooterMotor != null ? shooterMotor.getVelocity() : 0.0;
        double m2Vel = shooterMotor2 != null ? shooterMotor2.getVelocity() : 0.0;
        double avgVel = (shooterMotor != null && shooterMotor2 != null) ? (m1Vel + m2Vel) / 2.0 : (shooterMotor != null ? m1Vel : m2Vel);
        double avgRPM = (avgVel * 60.0) / 28.0;
        double avgErrorRPM = curTargetRPM - avgRPM;

        telemetry.addData("--- PIDF Shooter Testing ---", "");
        telemetry.addData("Target RPM", "%.0f RPM (A=3500 ON/OFF | B=2000 ON/OFF)", curTargetRPM);
        telemetry.addData("Step Size (Bumpers)", "%.4f", currentStep);
        telemetry.addData("P Gain (DPAD Up/Down)", "%.4f", P);
        telemetry.addData("F Gain (DPAD Right/Left)", "%.4f", F);
        
        telemetry.addData("Average Actual RPM", "%.0f RPM", avgRPM);
        telemetry.addData("RPM Error", "%.0f RPM", avgErrorRPM);

        telemetry.update();
    }
}
