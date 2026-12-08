package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.RobotConstants;

public class LimeLightSubsystem {
    private Limelight3A limelight;

    public LimeLightSubsystem(HardwareMap hardwareMap) {
        try {
            this.limelight = hardwareMap.get(Limelight3A.class, RobotConstants.Hardware.LIME_LIGHT);
            if (this.limelight != null) {
                this.limelight.setPollRateHz(100);
                this.limelight.start();
            }
        } catch (Exception ignored) {}
    }

    public Limelight3A getLimelight() {
        return limelight;
    }

    public boolean isConnected() {
        return limelight != null && limelight.isConnected();
    }

    public double getShooterSpeedUsingLL() {
        if (limelight != null && limelight.getLatestResult() != null) {
            return Math.sqrt(1 / limelight.getLatestResult().getTa()) * RobotConstants.Tuning.TA_TO_SPEED;
        }
        return 0.0;
    }

    public LLResult getLimelightResult() {
        return limelight != null ? limelight.getLatestResult() : null;
    }
}
