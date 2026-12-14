package org.firstinspires.ftc.teamcode.Commands.TurretCommands;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.seattlesolvers.solverslib.command.CommandBase;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.Subsystems.LimeLightSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TurretSubsystem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Default command for TurretSubsystem that uses Limelight vision
 * to automatically track and aim at the middle of Red or Blue alliance AprilTag clusters.
 */
public class TurretDefaultCommand extends CommandBase {
    public enum Alliance {
        BLUE, RED
    }

    private final TurretSubsystem turret;
    private final LimeLightSubsystem limelight;
    private Alliance alliance;

    // AprilTag ID Clusters
    // Blue Alliance Clusters: 38-41 and 42-45
    private static final List<Integer> BLUE_TAGS = Arrays.asList(38, 39, 40, 41, 42, 43, 44, 45);

    // Red Alliance Clusters: 30-33 and 34-37
    private static final List<Integer> RED_TAGS = Arrays.asList(30, 31, 32, 33, 34, 35, 36, 37);

    // Tuning constants
    private static final double kP = 0.35;          //  Proportional tracking gain
    private static final double DEADBAND = 5.0;     // Deadband threshold in degrees
    private static final double MAX_STEP = 40.0;    // Max degrees per tick

    public TurretDefaultCommand(TurretSubsystem turret, LimeLightSubsystem limelight, Alliance alliance) {
        this.turret = turret;
        this.limelight = limelight;
        this.alliance = alliance;
        addRequirements(turret);
    }

    public TurretDefaultCommand(TurretSubsystem turret, LimeLightSubsystem limelight) {
        this(turret, limelight, Alliance.BLUE); // Default to BLUE alliance if unspecified
    }

    public void setAlliance(Alliance alliance) {
        this.alliance = alliance;
    }

    public Alliance getAlliance() {
        return alliance;
    }

    @Override
    public void execute() {
        super.execute();
        LLResult result = limelight.getLimelightResult();

        if (result != null && result.isValid()) {
            List<LLResultTypes.FiducialResult> fiducials = result.getFiducialResults();
            List<Integer> targetTagIds = (alliance == Alliance.BLUE) ? BLUE_TAGS : RED_TAGS;

            // Filter detected tags to match only our alliance cluster IDs
            List<LLResultTypes.FiducialResult> validClusterTags = new ArrayList<>();
            if (fiducials != null) {
                for (LLResultTypes.FiducialResult tag : fiducials) {
                    if (targetTagIds.contains(tag.getFiducialId())) {
                        validClusterTags.add(tag);
                    }
                }
            }

            double tx = 0.0;
            boolean hasTarget = false;

            if (!validClusterTags.isEmpty()) {
                // Average tx across all visible tags in the cluster to aim dead-center of the cluster
                double totalTx = 0.0;
                for (LLResultTypes.FiducialResult tag : validClusterTags) {
                    totalTx += tag.getTargetXDegrees();
                }
                tx = totalTx / validClusterTags.size();
                hasTarget = true;
            } else if (fiducials == null || fiducials.isEmpty()) {
                // Fallback to primary Limelight result tx if fiducial array is empty
                tx = result.getTx();
                hasTarget = true;
            }

            if (hasTarget && Math.abs(tx) > DEADBAND) {
                double adjustment = RobotConstants.clamp(tx * kP, -MAX_STEP, MAX_STEP);
                double currentAngle = turret.getAngle();
                turret.setAngle(currentAngle - adjustment);
            }
        }
    }
}
