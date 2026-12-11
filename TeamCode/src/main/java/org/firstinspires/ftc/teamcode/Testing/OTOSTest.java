package org.firstinspires.ftc.teamcode.Testing;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.FollowerConstants;
import com.pedropathing.localization.Pose;
import com.pedropathing.localization.constants.OTOSConstants;
import com.qualcomm.hardware.sparkfun.SparkFunOTOS;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.util.Locale;

/**
 * Diagnostic and Calibration OpMode for the SparkFun OTOS sensor and Pedro Pathing PID constants.
 *
 * Controls:
 * - [A] Button: Reset tracking pose to (0, 0, 0) for 100-inch linear calibration test
 * - [B] Button: Reset tracking pose to (0, 0, 0) for 10-turn (3600°) angular calibration test
 * - [X] Button: Re-calibrate OTOS internal IMU
 */
@TeleOp(name = "OTOSTest", group = "Testing")
public class OTOSTest extends OpMode {

    private Follower follower;
    private SparkFunOTOS otos;

    private boolean buttonAPressedLast = false;
    private boolean buttonBPressedLast = false;
    private boolean buttonXPressedLast = false;

    @Override
    public void init() {
        // Initialize Pedro Pathing Follower and constants
        follower = Constants.createFollower(hardwareMap);

        // Get direct reference to SparkFun OTOS sensor
        try {
            otos = hardwareMap.get(SparkFunOTOS.class, RobotConstants.Hardware.OTOS_SENSOR);
            if (otos != null) {
                otos.setLinearUnit(DistanceUnit.INCH);
                otos.setAngularUnit(AngleUnit.DEGREES);
                otos.resetTracking();
            }
        } catch (Exception ignored) {}

        telemetry.addData("Status", "OtosTest Initialized. Press START to begin calibration.");
        telemetry.update();
    }

    @Override
    public void loop() {
        // Update Pedro Pathing Follower
        if (follower != null) {
            follower.update();
        }

        // Button Debouncing for Control Actions
        if (gamepad1.a && !buttonAPressedLast) {
            if (otos != null) otos.resetTracking();
            if (follower != null) follower.setStartingPose(new Pose(0, 0, 0));
            buttonAPressedLast = true;
        } else if (!gamepad1.a) {
            buttonAPressedLast = false;
        }

        if (gamepad1.b && !buttonBPressedLast) {
            if (otos != null) otos.resetTracking();
            if (follower != null) follower.setStartingPose(new Pose(0, 0, 0));
            buttonBPressedLast = true;
        } else if (!gamepad1.b) {
            buttonBPressedLast = false;
        }

        if (gamepad1.x && !buttonXPressedLast) {
            if (otos != null) otos.calibrateImu();
            buttonXPressedLast = true;
        } else if (!gamepad1.x) {
            buttonXPressedLast = false;
        }

        // Read current OTOS position
        SparkFunOTOS.Pose2D pos = (otos != null) ? otos.getPosition() : new SparkFunOTOS.Pose2D(0, 0, 0);
        double xInches = pos.x;
        double yInches = pos.y;
        double headingDeg = pos.h;
        double linearDist = Math.hypot(xInches, yInches);

        // Calculate Linear Scalar adjustment (Target: 100 inches)
        double currentLinearScalar = OTOSConstants.linearScalar;
        double recommendedLinearScalar = (linearDist > 1.0)
                ? currentLinearScalar * (100.0 / linearDist)
                : currentLinearScalar;

        // Calculate Angular Scalar adjustment (Target: 10 full turns = 3600 degrees)
        double currentAngularScalar = OTOSConstants.angularScalar;
        double absHeadingDeg = Math.abs(headingDeg);
        double recommendedAngularScalar = (absHeadingDeg > 10.0)
                ? currentAngularScalar * (3600.0 / absHeadingDeg)
                : currentAngularScalar;

        // --- TELEMETRY DISPLAY ---
        telemetry.addLine("=== OTOS CALIBRATION & DIAGNOSTIC TEST ===");
        telemetry.addLine("Controls: [A] Reset Pose | [B] Reset Heading | [X] Calibrate IMU");
        telemetry.addLine();

        // 1. Live Position & Heading
        telemetry.addLine("--- 1. REAL-TIME OTOS POSE ---");
        telemetry.addData("X Position", String.format(Locale.ROOT, "%.2f in", xInches));
        telemetry.addData("Y Position", String.format(Locale.ROOT, "%.2f in", yInches));
        telemetry.addData("Linear Travel (Distance)", String.format(Locale.ROOT, "%.2f in", linearDist));
        telemetry.addData("Heading Angle", String.format(Locale.ROOT, "%.2f° (%.4f rad)", headingDeg, Math.toRadians(headingDeg)));
        if (follower != null) {
            telemetry.addData("Pedro Follower Pose", String.format(Locale.ROOT, "X: %.1f, Y: %.1f, Heading: %.1f°",
                    follower.getPose().getX(), follower.getPose().getY(), Math.toDegrees(follower.getPose().getHeading())));
        }
        telemetry.addLine();

        // 2. Linear Calibration
        telemetry.addLine("--- 2. LINEAR CALIBRATION (PUSH 100 INCHES) ---");
        telemetry.addData("Target Distance", "100.00 in");
        telemetry.addData("Measured Travel", String.format(Locale.ROOT, "%.2f in", linearDist));
        telemetry.addData("Current linearScalar", String.format(Locale.ROOT, "%.4f", currentLinearScalar));
        telemetry.addData("Calculated New linearScalar", String.format(Locale.ROOT, "%.4f  <- Set in Constants.java", recommendedLinearScalar));
        telemetry.addLine();

        // 3. Angular Calibration
        telemetry.addLine("--- 3. ANGULAR CALIBRATION (ROTATE 10 TURNS / 3600°) ---");
        telemetry.addData("Target Rotation", "3600.00° (10 turns)");
        telemetry.addData("Measured Rotation", String.format(Locale.ROOT, "%.2f°", headingDeg));
        telemetry.addData("Current angularScalar", String.format(Locale.ROOT, "%.4f", currentAngularScalar));
        telemetry.addData("Calculated New angularScalar", String.format(Locale.ROOT, "%.4f  <- Set in Constants.java", recommendedAngularScalar));
        telemetry.addLine();

        // 4. Pedro Pathing PID Constants
        telemetry.addLine("--- 4. PEDRO PATHING PID CONSTANTS ---");
        if (FollowerConstants.headingPIDFCoefficients != null) {
            telemetry.addData("Heading PIDF", String.format(Locale.ROOT, "P: %.3f, I: %.4f, D: %.4f, F: %.4f",
                    FollowerConstants.headingPIDFCoefficients.P,
                    FollowerConstants.headingPIDFCoefficients.I,
                    FollowerConstants.headingPIDFCoefficients.D,
                    FollowerConstants.headingPIDFCoefficients.F));
        }
        if (FollowerConstants.translationalPIDFCoefficients != null) {
            telemetry.addData("Translational PIDF", String.format(Locale.ROOT, "P: %.3f, I: %.4f, D: %.4f, F: %.4f",
                    FollowerConstants.translationalPIDFCoefficients.P,
                    FollowerConstants.translationalPIDFCoefficients.I,
                    FollowerConstants.translationalPIDFCoefficients.D,
                    FollowerConstants.translationalPIDFCoefficients.F));
        }

        telemetry.update();
    }
}
