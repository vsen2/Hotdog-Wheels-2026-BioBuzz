package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.FollowerConstants;
import com.pedropathing.localization.Localizers;
import com.pedropathing.localization.constants.OTOSConstants;
import com.pedropathing.util.CustomFilteredPIDFCoefficients;
import com.pedropathing.util.CustomPIDFCoefficients;
import com.qualcomm.hardware.sparkfun.SparkFunOTOS;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.RobotConstants;

public class Constants {

    public static void initConstants() {
        // Drivetrain Motor Mapping & Directions
        FollowerConstants.leftFrontMotorName = RobotConstants.Hardware.FRONT_LEFT_MOTOR;
        FollowerConstants.leftRearMotorName = RobotConstants.Hardware.BACK_LEFT_MOTOR;
        FollowerConstants.rightFrontMotorName = RobotConstants.Hardware.FRONT_RIGHT_MOTOR;
        FollowerConstants.rightRearMotorName = RobotConstants.Hardware.BACK_RIGHT_MOTOR;

        FollowerConstants.leftFrontMotorDirection = DcMotorSimple.Direction.REVERSE;
        FollowerConstants.leftRearMotorDirection = DcMotorSimple.Direction.REVERSE;
        FollowerConstants.rightFrontMotorDirection = DcMotorSimple.Direction.FORWARD;
        FollowerConstants.rightRearMotorDirection = DcMotorSimple.Direction.FORWARD;

        // Mass and Acceleration Constants
        FollowerConstants.mass = 13.335;
        FollowerConstants.forwardZeroPowerAcceleration = -659.569;
        FollowerConstants.lateralZeroPowerAcceleration = -0.488;

        // PIDF Coefficients
        FollowerConstants.headingPIDFCoefficients = new CustomPIDFCoefficients(1.7, 0.01, 0.01, 0.03);
        FollowerConstants.translationalPIDFCoefficients = new CustomPIDFCoefficients(0.1, 0.0006, 0.01, 0);
        FollowerConstants.drivePIDFCoefficients = new CustomFilteredPIDFCoefficients(0.0003, 0.000175, 0.00002, 0.0006, 0.01);

        // OTOS Localizer Configuration
        FollowerConstants.localizers = Localizers.OTOS;
        OTOSConstants.hardwareMapName = RobotConstants.Hardware.OTOS_SENSOR;
        OTOSConstants.offset = new SparkFunOTOS.Pose2D(-4.5, 4.8, Math.toRadians(-90));
        OTOSConstants.linearUnit = DistanceUnit.INCH;
        OTOSConstants.angleUnit = AngleUnit.RADIANS;
        OTOSConstants.linearScalar = 100.0;
        OTOSConstants.angularScalar = 0.9915;
    }

    public static Follower createFollower(HardwareMap hardwareMap) {
        initConstants();
        return new Follower(hardwareMap);
    }
}
