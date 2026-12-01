package org.firstinspires.ftc.teamcode.Testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import org.firstinspires.ftc.teamcode.RobotConstants;

@TeleOp(name = "Motor Mapping Test", group = "Testing")
public class MotorTest extends OpMode {
    private DcMotor frontLeft;
    private DcMotor backLeft;
    private DcMotor frontRight;
    private DcMotor backRight;

    @Override
    public void init() {
        // Initialize motors using RobotConstants hardware names
        frontLeft  = hardwareMap.get(DcMotor.class, RobotConstants.Hardware.FRONT_LEFT_MOTOR);
        backLeft   = hardwareMap.get(DcMotor.class, RobotConstants.Hardware.BACK_LEFT_MOTOR);
        frontRight = hardwareMap.get(DcMotor.class, RobotConstants.Hardware.FRONT_RIGHT_MOTOR);
        backRight  = hardwareMap.get(DcMotor.class, RobotConstants.Hardware.BACK_RIGHT_MOTOR);

        // Reset power behavior
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addData("Status", "Motor Test Initialized. Press A, B, X, Y to test motors.");
        telemetry.update();
    }

    @Override
    public void loop() {
        // Map 4 gamepad buttons to 4 individual motors (spin at 0.3 power when held)
        frontLeft.setPower(gamepad1.a ? 0.3 : 0.0);
        backLeft.setPower(gamepad1.x ? 0.3 : 0.0);
        frontRight.setPower(gamepad1.b ? 0.3 : 0.0);
        backRight.setPower(gamepad1.y ? 0.3 : 0.0);

        // Telemetry feedback
        telemetry.addData("--- Motor Mapping Test ---", "");
        telemetry.addData("[A] Front Left", "%s (Power: %.1f)", RobotConstants.Hardware.FRONT_LEFT_MOTOR, frontLeft.getPower());
        telemetry.addData("[X] Back Left", "%s (Power: %.1f)", RobotConstants.Hardware.BACK_LEFT_MOTOR, backLeft.getPower());
        telemetry.addData("[B] Front Right", "%s (Power: %.1f)", RobotConstants.Hardware.FRONT_RIGHT_MOTOR, frontRight.getPower());
        telemetry.addData("[Y] Back Right", "%s (Power: %.1f)", RobotConstants.Hardware.BACK_RIGHT_MOTOR, backRight.getPower());
        telemetry.update();
    }
}
