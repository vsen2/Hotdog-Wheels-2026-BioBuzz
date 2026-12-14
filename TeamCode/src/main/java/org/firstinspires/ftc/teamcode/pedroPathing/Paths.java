package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.follower.Follower;
import com.pedropathing.localization.Pose;
import com.pedropathing.pathgen.BezierLine;
import com.pedropathing.pathgen.PathBuilder;
import com.pedropathing.pathgen.PathChain;
import com.pedropathing.pathgen.Point;

public class Paths {

    /**
     * Straight Line Autonomous path to move the robot directly from the starting position
     * into the parking spot.
     */
    public static class ParkPath {
        public PathChain parkPath;
        public Pose startPose = new Pose(60.0, 2.0, Math.toRadians(90));
        public Pose midPose = new Pose(30.0, 6.0, Math.toRadians(90));
        public Pose parkPose = new Pose(24.0, 70.0, Math.toRadians(90));
        public ParkPath(Follower follower) {
            PathBuilder builder = new PathBuilder();

            Point startPoint = new Point(startPose);
            Point midPoint = new Point(midPose);
            Point endPoint   = new Point(parkPose);

            builder.addPath(new BezierLine(startPoint, midPoint));
            builder.setLinearHeadingInterpolation(Math.toRadians(90), Math.toRadians(90));
            builder.addPath(new BezierLine(midPoint, endPoint));
            builder.setLinearHeadingInterpolation(Math.toRadians(90), Math.toRadians(90));
            parkPath = builder.build();
        }

        public Pose getStartPos() {
            return startPose;
        }
    }
    public static class ParkPath2 {
        public PathChain parkPath2;
        public Pose startPose = new Pose(30.0, 2.0, Math.toRadians(90));
        public Pose parkPose = new Pose(15.0, 76.0, Math.toRadians(90));
        public ParkPath2(Follower follower) {
            PathBuilder builder = new PathBuilder();

            Point startPoint = new Point(startPose);
            Point endPoint   = new Point(parkPose);

            builder.addPath(new BezierLine(startPoint, endPoint));
            builder.setLinearHeadingInterpolation(Math.toRadians(90), Math.toRadians(90));
            parkPath2 = builder.build();
        }

        public Pose getStartPos() {
            return startPose;
        }
    }
}
