package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.follower.Follower;
import com.pedropathing.localization.Pose;
import com.pedropathing.pathgen.BezierLine;
import com.pedropathing.pathgen.PathBuilder;
import com.pedropathing.pathgen.PathChain;
import com.pedropathing.pathgen.Point;

public class Paths {

    /**
     * Simple Autonomous path to move the robot out of the starting position.
     */
    public static class ParkPath {
        public PathChain parkPath;
        public Pose startPose = new Pose(12.0, 60.0, Math.toRadians(90));
        public Pose parkPose = new Pose(36.0, 60.0, Math.toRadians(90));

        public ParkPath(Follower follower) {
            PathBuilder builder = new PathBuilder();
            builder.addPath(new BezierLine(new Point(startPose), new Point(parkPose)));
            builder.setLinearHeadingInterpolation(Math.toRadians(90), Math.toRadians(90));
            parkPath = builder.build();
        }

        public Pose getStartPos() {
            return startPose;
        }
    }
}
