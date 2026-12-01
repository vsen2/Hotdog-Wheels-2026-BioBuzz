package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.servos.ServoEx;
import org.firstinspires.ftc.teamcode.RobotConstants;

public class TurretSubsystem extends SubsystemBase {
    public ServoEx turretRight;
    public ServoEx turretLeft;

    // Physical goBILDA 5-turn servo full hardware capacity (5 * 360° = 1800° for 0.0 to 1.0 PWM range)
    public static final double HARDWARE_MIN = 0.0;
    public static final double HARDWARE_MAX = 1800.0;

    // Desired turret software limits: 540° total travel (270° Left and 270° Right from 900° center)
    public static final double CENTER_ANGLE = 900.0;                      // 2.5 turns (PWM 0.50)
    public static final double MIN_ANGLE    = CENTER_ANGLE - 270.0;       // 630° (PWM 0.35)
    public static final double MAX_ANGLE    = CENTER_ANGLE + 270.0;       // 1170° (PWM 0.65)

    private double currentAngle = CENTER_ANGLE;

    /**
     * Standard constructor mapping 5-turn physical servos with 540° software limits.
     */
    public TurretSubsystem(HardwareMap hardwareMap) {
        this.turretLeft  = new ServoEx(hardwareMap, RobotConstants.Hardware.TURRET_SERVO_LEFT, HARDWARE_MIN, HARDWARE_MAX);
        this.turretRight = new ServoEx(hardwareMap, RobotConstants.Hardware.TURRET_SERVO_RIGHT, HARDWARE_MIN, HARDWARE_MAX);

        // Invert right servo so opposing physical mounting rotates together
        this.turretRight.setInverted(true);

        center();
    }

    /**
     * Custom String[] array constructor mapping 5-turn physical servos with 540° software limits.
     */
    public TurretSubsystem(String[] shooter, HardwareMap hardwareMap) {
        if (shooter != null && shooter.length > 2) {
            this.turretLeft  = new ServoEx(hardwareMap, shooter[1], HARDWARE_MIN, HARDWARE_MAX);
            this.turretRight = new ServoEx(hardwareMap, shooter[2], HARDWARE_MIN, HARDWARE_MAX);
        } else {
            this.turretLeft  = new ServoEx(hardwareMap, RobotConstants.Hardware.TURRET_SERVO_LEFT, HARDWARE_MIN, HARDWARE_MAX);
            this.turretRight = new ServoEx(hardwareMap, RobotConstants.Hardware.TURRET_SERVO_RIGHT, HARDWARE_MIN, HARDWARE_MAX);
        }

        // Invert right servo so opposing physical mounting rotates together
        this.turretRight.setInverted(true);

        center();
    }

    /**
     * Sets turret target angle in degrees (clamped between 630.0° and 1170.0°, for 540° total motion).
     *
     * @param angleDegrees Target angle in degrees
     */
    public void setAngle(double angleDegrees) {
        this.currentAngle = RobotConstants.clamp(angleDegrees, MIN_ANGLE, MAX_ANGLE);
        if (turretLeft != null) {
            turretLeft.set(this.currentAngle);
        }
        if (turretRight != null) {
            turretRight.set(this.currentAngle); // setInverted(true) handles opposing direction
        }
    }

    /**
     * Centers the turret at 900 degrees (2.5 turns).
     */
    public void center() {
        setAngle(CENTER_ANGLE);
    }

    public double getAngle() {
        return currentAngle;
    }
}
