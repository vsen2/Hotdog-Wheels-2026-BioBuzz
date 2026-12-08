package org.firstinspires.ftc.teamcode.Commands.TurretCommands;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.seattlesolvers.solverslib.command.CommandBase;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.Subsystems.LimeLightSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TurretSubsystem;

/**
 * Default command for TurretSubsystem that uses Limelight vision
 * to automatically track and aim the turret at AprilTags/targets smoothly without oscillating.
 */
public class TurretDefaultCommand extends CommandBase {
    private final TurretSubsystem turret;
    private final LimeLightSubsystem limelight;

    // Tuning constants to stop back-and-forth oscillation
    private static final double kP = 0.25;          // Reduced gain so it doesn't overshoot
    private static final double DEADBAND = 3.0;     // Ignore error under 1.0° (stops camera noise jitter)
    private static final double MAX_STEP = 25.0;    // Max degrees turret can adjust per loop tick

    public TurretDefaultCommand(TurretSubsystem turret, LimeLightSubsystem limelight) {
        this.turret = turret;
        this.limelight = limelight;
        addRequirements(turret);
    }

    @Override
    public void execute() {
        super.execute();
        LLResult result = limelight.getLimelightResult();

        if (result != null && result.isValid()) {
            double tx = result.getTx(); // Horizontal angle error from target center

            // 1. Deadband check: if within 1.0° of target center, stay steady
            if (Math.abs(tx) > DEADBAND) {
                // 2. Calculate proportional adjustment
                double adjustment = tx * kP;

                // 3. Limit maximum adjustment per frame to prevent jerking/overshooting
                adjustment = RobotConstants.clamp(adjustment, -MAX_STEP, MAX_STEP);

                // 4. Update turret angle
                double currentAngle = turret.getAngle();
                turret.setAngle(currentAngle - adjustment);
            }
        }
    }
}
