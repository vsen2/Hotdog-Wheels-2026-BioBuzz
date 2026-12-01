package org.firstinspires.ftc.teamcode.CompCode;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.pedroPathing.Paths;

@Autonomous(name = "Park Autonomous", group = "Comp Code")
public class ParkAuto extends LinearOpMode {

    private Follower follower;
    private Paths.ParkPath parkPath;

    @Override
    public void runOpMode() {
        // 1. Initialize Pedro Pathing Follower
        follower = Constants.createFollower(hardwareMap);

        // 2. Create the Autonomous Path & set the Starting Pose
        parkPath = new Paths.ParkPath(follower);
        follower.setStartingPose(parkPath.getStartPos());

        telemetry.addData("Status", "Autonomous Initialized");
        telemetry.addData("Starting Pose X", parkPath.getStartPos().getX());
        telemetry.addData("Starting Pose Y", parkPath.getStartPos().getY());
        telemetry.update();

        // 3. Wait for driver to press INIT and START on Driver Station
        waitForStart();

        // 4. Command follower to execute the parking path
        follower.followPath(parkPath.parkPath);

        // 5. Main loop updating Pedro Pathing position & drive control
        while (opModeIsActive()) {
            follower.update();

            telemetry.addData("Status", "Executing Autonomous Path");
            telemetry.addData("Robot Pose X", "%.2f", follower.getPose().getX());
            telemetry.addData("Robot Pose Y", "%.2f", follower.getPose().getY());
            telemetry.addData("Robot Heading (deg)", "%.2f", Math.toDegrees(follower.getPose().getHeading()));
            telemetry.update();
        }
    }
}
