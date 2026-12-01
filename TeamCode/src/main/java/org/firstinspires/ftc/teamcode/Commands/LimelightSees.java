package org.firstinspires.ftc.teamcode.Commands;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.seattlesolvers.solverslib.command.CommandBase;
import org.firstinspires.ftc.teamcode.Subsystems.LimelightSubsystem;

import java.util.List;
import java.util.Locale;

/**
 * Command for testing that continuously checks if the Limelight detects a target/AprilTag
 * and prints detection status and tag area to telemetry.
 */
public class LimelightSees extends CommandBase {
    private final LimelightSubsystem limelightSubsystem;
    private final TelemetryManager telemetryM;

    public LimelightSees(LimelightSubsystem limelightSubsystem) {
        this.limelightSubsystem = limelightSubsystem;
        this.telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
    }

    @Override
    public void execute() {
        super.execute();
        LLResult result = limelightSubsystem.getLimelightResult();
        if (result != null && result.isValid()) {
            List<LLResultTypes.FiducialResult> aprilTags = result.getFiducialResults();
            if (!aprilTags.isEmpty()) {
                telemetryM.addData("Limelight Test", "AprilTag Detected!");
                telemetryM.addData("AprilTag ID", aprilTags.get(0).getFiducialId());
                telemetryM.addData("AprilTag Area", String.format(Locale.ROOT, "%.2f%%", aprilTags.get(0).getTargetArea()));
            } else {
                telemetryM.addData("Limelight Test", "Valid target, but no AprilTag");
            }
        } else {
            telemetryM.addData("Limelight Test", "Searching for target...");
        }
    }

    @Override
    public boolean isFinished() {
        // Return false so this test command runs continuously in the background
        return false;
    }
}
