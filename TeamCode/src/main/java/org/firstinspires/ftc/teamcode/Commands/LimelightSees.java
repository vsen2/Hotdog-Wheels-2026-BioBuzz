package org.firstinspires.ftc.teamcode.Commands;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.seattlesolvers.solverslib.command.CommandBase;
import org.firstinspires.ftc.teamcode.Subsystems.LimeLightSubsystem;

import java.util.List;

/**
 * Command for testing that continuously checks if the Limelight detects a target/AprilTag.
 */
public class LimelightSees extends CommandBase {
    private final LimeLightSubsystem limelightSubsystem;

    public LimelightSees(LimeLightSubsystem limelightSubsystem) {
        this.limelightSubsystem = limelightSubsystem;
    }

    @Override
    public void execute() {
        super.execute();
        LLResult result = limelightSubsystem.getLimelightResult();
        if (result != null && result.isValid()) {
            List<LLResultTypes.FiducialResult> aprilTags = result.getFiducialResults();
            if (!aprilTags.isEmpty()) {
                // AprilTag Detected
            }
        }
    }

    @Override
    public boolean isFinished() {
        // Return false so this test command runs continuously in the background
        return false;
    }
}
