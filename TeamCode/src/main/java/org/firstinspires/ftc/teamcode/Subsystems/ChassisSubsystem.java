package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import com.qualcomm.hardware.sparkfun.SparkFunOTOS;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.RobotConstants;

public class ChassisSubsystem extends SubsystemBase {
    DcMotor frontLeft, frontRight, backLeft, backRight;
    HardwareMap hardwareMap;
    IMU imu;
    SparkFunOTOS otos;
    VoltageSensor voltageSensor;

    public ChassisSubsystem(HardwareMap hardwareMap) {
        this.hardwareMap = hardwareMap;

        try {
            this.voltageSensor = hardwareMap.voltageSensor.iterator().next();
        } catch (Exception ignored) {}

        // Map Drivetrain Motors
        frontLeft  = hardwareMap.get(DcMotor.class, RobotConstants.Hardware.FRONT_LEFT_MOTOR);
        backLeft   = hardwareMap.get(DcMotor.class, RobotConstants.Hardware.BACK_LEFT_MOTOR);
        frontRight = hardwareMap.get(DcMotor.class, RobotConstants.Hardware.FRONT_RIGHT_MOTOR);
        backRight  = hardwareMap.get(DcMotor.class, RobotConstants.Hardware.BACK_RIGHT_MOTOR);

        // Set Drivetrain Motor Directions (due to mounting symmetry, motors are inverse on one side)
        frontLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        backLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        // Set Brake Modes
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Initialize IMU
        imu = hardwareMap.get(IMU.class, "imu");
        imu.initialize(new IMU.Parameters(
                new RevHubOrientationOnRobot(
                        RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                        RevHubOrientationOnRobot.UsbFacingDirection.UP
                )
        ));
    }

    private double getCompensatedPower(double power) {
        if (voltageSensor == null) return power;
        double currentVoltage = voltageSensor.getVoltage();
        double scale = 12.0 / Math.max(currentVoltage, 9.0);
        return RobotConstants.clamp(power * scale, -1.0, 1.0);
    }

    public void driveRobotOriented(double forward, double strafe, double turn) {
        double correctedStrafe = -strafe;
        double denominator = Math.max(Math.abs(forward) + Math.abs(correctedStrafe) + Math.abs(turn), 1.0);
        
        double flPower = (forward + correctedStrafe + turn) / denominator;
        double blPower = (forward - correctedStrafe + turn) / denominator;
        double frPower = (forward - correctedStrafe - turn) / denominator;
        double brPower = (forward + correctedStrafe - turn) / denominator;

        frontLeft.setPower(getCompensatedPower(flPower));
        backLeft.setPower(getCompensatedPower(blPower));
        frontRight.setPower(getCompensatedPower(frPower));
        backRight.setPower(getCompensatedPower(brPower));
    }

    public void driveFieldOriented(double forward, double strafe, double turn) {
        double correctedStrafe = -strafe;
        double botHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);

        double rotX = correctedStrafe * Math.cos(-botHeading) - forward * Math.sin(-botHeading);
        double rotY = correctedStrafe * Math.sin(-botHeading) + forward * Math.cos(-botHeading);

        double denominator = Math.max(Math.abs(rotY) + Math.abs(rotX) + Math.abs(turn), 1.0);

        double flPower = (rotY + rotX + turn) / denominator;
        double blPower = (rotY - rotX + turn) / denominator;
        double frPower = (rotY - rotX - turn) / denominator;
        double brPower = (rotY + rotX - turn) / denominator;

        frontLeft.setPower(getCompensatedPower(flPower));
        backLeft.setPower(getCompensatedPower(blPower));
        frontRight.setPower(getCompensatedPower(frPower));
        backRight.setPower(getCompensatedPower(brPower));
    }

    public void fieldOriented(double strafe, double forward, double turn) {
        driveFieldOriented(forward, strafe, turn);
    }

    public void resetYaw() {
        imu.resetYaw();
    }

    public void setStartPoseOTOS(SparkFunOTOS.Pose2D pose) {
        if (otos == null) {
            otos = hardwareMap.get(SparkFunOTOS.class, RobotConstants.Hardware.OTOS_SENSOR);
        }
        if (otos != null) {
            otos.setPosition(pose);
        }
    }

    public SparkFunOTOS getOtos() {
        if (otos == null) {
            otos = hardwareMap.get(SparkFunOTOS.class, RobotConstants.Hardware.OTOS_SENSOR);
        }
        return otos;
    }

    public void stop() {
        frontLeft.setPower(0);
        backLeft.setPower(0);
        frontRight.setPower(0);
        backRight.setPower(0);
    }

    @Override
    public void periodic() {
        super.periodic();
    }
}
