package org.firstinspires.ftc.teamcode.CompCode;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.command.CommandScheduler;

import org.firstinspires.ftc.teamcode.Commands.TurretCommands.TurretDefaultCommand;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.LimeLightSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.pedroPathing.Paths;

import java.util.Locale;

@Autonomous(name = "Simple park and shoot auto", group = "Comp Code")
public class ParkAuto extends LinearOpMode {

    private Follower follower;
    private Paths.ParkPath parkPath;

    private ShooterSubsystem shooterSubsystem;
    private IntakeSubsystem intakeSubsystem;
    private TurretSubsystem turretSubsystem;
    private LimeLightSubsystem limelightSubsystem;
    private TurretDefaultCommand turretAutoAim;

    private static final double GOAL_RPM = 3500.0; // Target shooting RPM goal

    @Override
    public void runOpMode() {
        // 1. Initialize Pedro Pathing Follower
        follower   = Constants.createFollower(hardwareMap);

        // 2. Initialize Subsystems for Shooting & Auto-Aiming
        shooterSubsystem   = new ShooterSubsystem(hardwareMap, telemetry);
        intakeSubsystem    = new IntakeSubsystem(hardwareMap);
        turretSubsystem    = new TurretSubsystem(hardwareMap);
        limelightSubsystem = new LimeLightSubsystem(hardwareMap);

        // 3. Auto-aim command for Limelight AprilTag tracking
        turretAutoAim = new TurretDefaultCommand(turretSubsystem, limelightSubsystem, TurretDefaultCommand.Alliance.BLUE);

        // 4. Create the Autonomous Path & set the Starting Pose (Back against wall)
        parkPath = new Paths.ParkPath(follower);
        follower.setStartingPose(parkPath.getStartPos());

        telemetry.addData("Status", "Autonomous Initialized (Back Against Wall)");
        telemetry.addData("Shooter Goal RPM", GOAL_RPM);
        telemetry.update();

        // 5. Wait for driver to press INIT and START on Driver Station
        waitForStart();

        // 6. Lock Turret dead-center at 900 degrees for the entire autonomous
        turretSubsystem.setAngle(900.0);

        ElapsedTime timer = new ElapsedTime();

        // -------------------------------------------------------------
        // STEP 1: Spin Flywheel Motors to Target 5400 RPM for 1 second
        // -------------------------------------------------------------
        shooterSubsystem.setShooterTargetRPM(GOAL_RPM);
        timer.reset();

        while (opModeIsActive() && timer.seconds() < 1.0) {
            CommandScheduler.getInstance().run();
            follower.update();
            shooterSubsystem.setShooterTargetRPM(GOAL_RPM);

            double m1RPM = shooterSubsystem.getRPM();
            double m2RPM = shooterSubsystem.getRPM2();

            telemetry.addData("Status", "Step 1/4: Spooling Shooter to 5400 RPM (1s)");
            telemetry.addData("Goal RPM", GOAL_RPM);
            telemetry.addData("Motor 1 Speed", String.format(Locale.ROOT, "%.0f RPM (%s)", m1RPM, (m1RPM >= 5000) ? "GOAL REACHED" : "SPINNING UP"));
            telemetry.addData("Motor 2 Speed", String.format(Locale.ROOT, "%.0f RPM (%s)", m2RPM, (m2RPM >= 5000) ? "GOAL REACHED" : "SPINNING UP"));
            telemetry.update();
        }

        // -------------------------------------------------------------
        // -------------------------------------------------------------
        // STEP 2: Maintain set RPM + Intake for 5 seconds
        // -------------------------------------------------------------
        intakeSubsystem.intake();    // Intake ON to feed balls
        timer.reset();

        while (opModeIsActive() && timer.seconds() < 5.0) {
            CommandScheduler.getInstance().run();
            follower.update();
            shooterSubsystem.setShooterTargetRPM(GOAL_RPM);

            double m1RPM = shooterSubsystem.getRPM();
            double m2RPM = shooterSubsystem.getRPM2();

            telemetry.addData("Status", "Step 2/4: Shooting Balls (5s)");
            telemetry.addData("Goal RPM", GOAL_RPM);
            telemetry.addData("Motor 1 Speed", String.format(Locale.ROOT, "%.0f RPM (%s)", m1RPM, (m1RPM >= 3000) ? "GOAL REACHED" : "SPINNING UP"));
            telemetry.addData("Motor 2 Speed", String.format(Locale.ROOT, "%.0f RPM (%s)", m2RPM, (m2RPM >= 3000) ? "GOAL REACHED" : "SPINNING UP"));
            telemetry.update();
        }

        // -------------------------------------------------------------
        // STEP 3: Stop all shooting motors & intake
        // -------------------------------------------------------------
        shooterSubsystem.stopShooter();
        intakeSubsystem.stopIntake();

        telemetry.addData("Status", "Step 3/4: Shooting Complete, Motors Off");
        telemetry.update();

        // -------------------------------------------------------------
        // STEP 4: Drive out from wall into the parking spot
        // -------------------------------------------------------------
        follower.followPath(parkPath.parkPath);

        while (opModeIsActive() && follower.isBusy()) {
            CommandScheduler.getInstance().run();
            follower.update();

            telemetry.addData("Status", "Step 4/4: Moving to Parking Spot");
            telemetry.addData("Robot Pose X", follower.getPose().getX());
            telemetry.addData("Robot Pose Y", follower.getPose().getY());
            telemetry.update();
        }

        // -------------------------------------------------------------
        // STEP 5: Autonomous Complete - Idle Loop
        // -------------------------------------------------------------
        while (opModeIsActive()) {
            CommandScheduler.getInstance().run();
            follower.update();

            telemetry.addData("Status", "Autonomous Complete - Parked");
            telemetry.addData("Robot Pose X", follower.getPose().getX());
            telemetry.addData("Robot Pose Y", follower.getPose().getY());
            telemetry.update();
        }
    }
}
