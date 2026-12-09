package org.firstinspires.ftc.teamcode.CompCode;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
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

@Autonomous(name = "Park & Shoot Auto", group = "Comp Code")
public class ParkAuto extends LinearOpMode {

    private Follower follower;
    private Paths.ParkPath parkPath;

    private ShooterSubsystem shooterSubsystem;
    private IntakeSubsystem intakeSubsystem;
    private TurretSubsystem turretSubsystem;
    private LimeLightSubsystem limelightSubsystem;
    private TurretDefaultCommand turretAutoAim;
    private TelemetryManager telemetryM;

    private static final double GOAL_RPM = 5400.0; // Target shooting RPM goal

    @Override
    public void runOpMode() {
        // 1. Initialize Panels Telemetry & Pedro Pathing Follower
        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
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

        telemetryM.addData("Status", "Autonomous Initialized (Back Against Wall)");
        telemetryM.addData("Shooter Goal RPM", GOAL_RPM);
        telemetryM.update(telemetry);

        // 5. Wait for driver to press INIT and START on Driver Station
        waitForStart();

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
            turretAutoAim.execute(); // Turret locks onto AprilTag

            double m1RPM = shooterSubsystem.getRPM();
            double m2RPM = shooterSubsystem.getRPM2();

            telemetryM.addData("Status", "Step 1/4: Spooling Shooter to 5400 RPM (1s)");
            telemetryM.addData("Goal RPM", GOAL_RPM);
            telemetryM.addData("Motor 1 Speed", String.format(Locale.ROOT, "%.0f RPM (%s)", m1RPM, (m1RPM >= 5000) ? "GOAL REACHED" : "SPINNING UP"));
            telemetryM.addData("Motor 2 Speed", String.format(Locale.ROOT, "%.0f RPM (%s)", m2RPM, (m2RPM >= 5000) ? "GOAL REACHED" : "SPINNING UP"));
            telemetryM.update(telemetry);
        }

        // -------------------------------------------------------------
        // STEP 2: Maintain 5400 RPM + Intake + Open Gate for 3 seconds
        // -------------------------------------------------------------
        intakeSubsystem.intake();    // Intake ON to feed balls
        shooterSubsystem.openGate(); // Gate OPEN
        timer.reset();

        while (opModeIsActive() && timer.seconds() < 3.0) {
            CommandScheduler.getInstance().run();
            follower.update();
            shooterSubsystem.setShooterTargetRPM(GOAL_RPM);
            turretAutoAim.execute(); // Turret maintains AprilTag lock while shooting

            double m1RPM = shooterSubsystem.getRPM();
            double m2RPM = shooterSubsystem.getRPM2();

            telemetryM.addData("Status", "Step 2/4: Shooting Balls at 5400 RPM (3s)");
            telemetryM.addData("Goal RPM", GOAL_RPM);
            telemetryM.addData("Motor 1 Speed", String.format(Locale.ROOT, "%.0f RPM (%s)", m1RPM, (m1RPM >= 5000) ? "GOAL REACHED" : "SPINNING UP"));
            telemetryM.addData("Motor 2 Speed", String.format(Locale.ROOT, "%.0f RPM (%s)", m2RPM, (m2RPM >= 5000) ? "GOAL REACHED" : "SPINNING UP"));
            telemetryM.update(telemetry);
        }

        // -------------------------------------------------------------
        // STEP 3: Stop all shooting motors & close gate
        // -------------------------------------------------------------
        shooterSubsystem.stopShooter();
        intakeSubsystem.stopIntake();
        shooterSubsystem.closeGate();

        telemetryM.addData("Status", "Step 3/4: Shooting Complete, Motors Off");
        telemetryM.update(telemetry);

        // -------------------------------------------------------------
        // STEP 4: Drive out from wall into the parking spot
        // -------------------------------------------------------------
        follower.followPath(parkPath.parkPath);

        while (opModeIsActive() && follower.isBusy()) {
            CommandScheduler.getInstance().run();
            follower.update();
            turretAutoAim.execute(); // Turret continues auto-aiming

            telemetryM.addData("Status", "Step 4/4: Moving to Parking Spot");
            telemetryM.addData("Robot Pose X", follower.getPose().getX());
            telemetryM.addData("Robot Pose Y", follower.getPose().getY());
            telemetryM.update(telemetry);
        }

        // -------------------------------------------------------------
        // STEP 5: Autonomous Complete - Idle Loop
        // -------------------------------------------------------------
        while (opModeIsActive()) {
            CommandScheduler.getInstance().run();
            follower.update();

            telemetryM.addData("Status", "Autonomous Complete - Parked");
            telemetryM.addData("Robot Pose X", follower.getPose().getX());
            telemetryM.addData("Robot Pose Y", follower.getPose().getY());
            telemetryM.update(telemetry);
        }
    }
}
