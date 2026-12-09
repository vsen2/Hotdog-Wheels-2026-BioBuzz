package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.follower.Follower;
import com.pedropathing.localization.Pose;
import com.pedropathing.pathgen.BezierCurve;
import com.pedropathing.pathgen.PathBuilder;
import com.pedropathing.pathgen.PathChain;
import com.pedropathing.pathgen.Point;

public class Paths {

    /**
     * Curved Autonomous path to move the robot out of the starting position,
     * curving wider outward via a Bezier control point to completely clear the obstacle ("flower").
     */
    public static class ParkPath {
        public PathChain parkPath;
        public Pose startPose = new Pose(82.0, 5.0, Math.toRadians(90));
        public Pose parkPose = new Pose(130.0, 35.0, Math.toRadians(90));

        public ParkPath(Follower follower) {
            PathBuilder builder = new PathBuilder();

            // Define start, wider control point (curves out much more to avoid obstacle), and end point
            Point startPoint   = new Point(startPose);
            Point controlPoint = new Point(100.0, 50.0); // Pushed further out for a wide, sweeping arc
            Point endPoint     = new Point(parkPose);

            builder.addPath(new BezierCurve(startPoint, controlPoint, endPoint));
            builder.setLinearHeadingInterpolation(Math.toRadians(90), Math.toRadians(90));
            parkPath = builder.build();
        }

        public Pose getStartPos() {
            return startPose;
        }
    }
}
