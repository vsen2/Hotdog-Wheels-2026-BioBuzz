package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import org.firstinspires.ftc.teamcode.Subsystems.LimelightSubsystem;

import java.util.List;
import java.util.Locale;

@TeleOp(name = "Limelight AprilTag Test", group = "Testing")
public class LimelightTest extends CommandOpMode {
    private LimelightSubsystem limelightSubsystem;

    @Override
    public void initialize() {
        // Initialize Limelight Subsystem
        limelightSubsystem = new LimelightSubsystem(hardwareMap);

        telemetry.addData("Status", "Limelight Test Initialized");
        telemetry.update();
    }

    @Override
    public void run() {
        super.run();

        // Continuously poll Limelight results and print directly to Driver Station telemetry
        LLResult result = limelightSubsystem.getLimelightResult();
        if (result != null && result.isValid()) {
            List<LLResultTypes.FiducialResult> aprilTags = result.getFiducialResults();
            if (!aprilTags.isEmpty()) {
                telemetry.addData("AprilTag Status", "DETECTED! 🟢");
                telemetry.addData("AprilTag ID", aprilTags.get(0).getFiducialId());
                telemetry.addData("AprilTag Area", String.format(Locale.ROOT, "%.2f%%", aprilTags.get(0).getTargetArea()));
            } else {
                telemetry.addData("AprilTag Status", "Target seen, but no AprilTag 🟡");
            }
        } else {
            telemetry.addData("AprilTag Status", "Searching for target... 🔴");
        }
        telemetry.update();
    }
}
