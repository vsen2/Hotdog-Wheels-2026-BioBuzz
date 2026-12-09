package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@TeleOp(name = "PIDF shooter testing", group = "Testing")
public class PIDFshooterTesting extends OpMode {

    public DcMotorEx shooterMotor;
    public DcMotorEx shooterMotor2;
    
    // Target speeds in RPM
    public double highRPM = 2500;
    public double lowRPM = 1200;
    public double curTargetRPM = 0.0; // Start OFF by default (0 RPM)

    // Button state tracking to prevent rapid toggling
    private boolean buttonAPressedLast = false;
    private boolean buttonBPressedLast = false;
    private boolean dpadUpPressedLast = false;
    private boolean dpadDownPressedLast = false;
    private boolean dpadRightPressedLast = false;
    private boolean dpadLeftPressedLast = false;

    // F cannot be 0 if you expect the motor to move in RUN_USING_ENCODER! 
    // F acts as the baseline power.
    public double F = 0.00035; // Example custom F
    public double P = 0.0001;  // Example custom P

    // Step size tuning granularity ({10.0, 1.0, 0.1, 0.01, 0.001})
    private final double[] stepSizes = {10.0, 1.0, 0.1, 0.01, 0.001, 0.0001, 0.00001};
    private int stepIndex = 2; // Default to 0.1
    private boolean bumperPressedLast = false;

    @Override
    public void init() {
        telemetry.setMsTransmissionInterval(50);

        try {
            shooterMotor = hardwareMap.get(DcMotorEx.class, "shooterTop");
            shooterMotor.setDirection(DcMotor.Direction.REVERSE); // Reverse top motor to match ShooterSubsystem
            shooterMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER); // Use custom control loop!
        } catch (Exception ignored) {}

        try {
            shooterMotor2 = hardwareMap.get(DcMotorEx.class, "shooterBottom");
            shooterMotor2.setDirection(DcMotor.Direction.FORWARD); // Keep bottom motor forward to match ShooterSubsystem
            shooterMotor2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER); // Use custom control loop!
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

        // Button debouncing for DPAD (tuning)
        boolean dpadUp = gamepad1.dpad_up;
        boolean dpadDown = gamepad1.dpad_down;
        boolean dpadRight = gamepad1.dpad_right;
        boolean dpadLeft = gamepad1.dpad_left;

        // Tune P and F live using Gamepad 1 DPAD with active step size
        if (dpadUp && !dpadUpPressedLast)       { P += currentStep; }
        if (dpadDown && !dpadDownPressedLast)   { P = Math.max(0, P - currentStep); }
        if (dpadRight && !dpadRightPressedLast) { F += currentStep; }
        if (dpadLeft && !dpadLeftPressedLast)   { F = Math.max(0, F - currentStep); }

        dpadUpPressedLast = dpadUp;
        dpadDownPressedLast = dpadDown;
        dpadRightPressedLast = dpadRight;
        dpadLeftPressedLast = dpadLeft;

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

        // Calculate average velocity, error, and RPM across both motors
        double m1Vel = shooterMotor != null ? Math.abs(shooterMotor.getVelocity()) : 0.0;
        double m2Vel = shooterMotor2 != null ? Math.abs(shooterMotor2.getVelocity()) : 0.0;
        double avgVel = (shooterMotor != null && shooterMotor2 != null) ? (m1Vel + m2Vel) / 2.0 : (shooterMotor != null ? m1Vel : m2Vel);
        double avgRPM = (avgVel * 60.0) / 28.0;
        double avgErrorRPM = curTargetRPM - avgRPM;

        // CUSTOM SOFTWARE PIDF LOOP
        double power = 0.0;
        if (curTargetRPM > 0.0) {
            double errorTicks = targetVelocityTicksPerSec - avgVel;
            // P = Proportional response to error
            // F = Feedforward base power (Target Velocity / 2800 max ticks/s)
            power = (errorTicks * P) + (targetVelocityTicksPerSec * F);
            
            // Limit power between 0.0 and 1.0
            power = Math.max(0.0, Math.min(1.0, power));
        }

        if (shooterMotor != null) {
            shooterMotor.setPower(power);
        }
        if (shooterMotor2 != null) {
            shooterMotor2.setPower(power);
        }

        telemetry.addData("--- PIDF Shooter Testing ---", "");
        telemetry.addData("Target RPM", "%.0f RPM", curTargetRPM);
        telemetry.addData("Step Size (Bumpers)", "%.6f", currentStep);
        telemetry.addData("P Gain (DPAD Up/Down)", "%.6f", P);
        telemetry.addData("F Gain (DPAD Right/Left)", "%.6f", F);
        
        telemetry.addData("Average Actual RPM", "%.0f RPM", avgRPM);
        telemetry.addData("RPM Error", "%.0f RPM", avgErrorRPM);

        telemetry.update();
    }
}
