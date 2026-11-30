package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

public class Field {
    public enum Hives {
        rightHive,
        leftHive
    }

    public static class HivePipelines{
        public static final int redRight = 0;
        public static final int blueLeft = 1;
        public static final int redLeft = 2;
        public static final int blueRight = 3;
    }

    public static class HivePositions {
        public static final Pose2D leftHive = new Pose2D(DistanceUnit.INCH, 72.0, 60, AngleUnit.DEGREES, 0);
        public static final Pose2D rightHive = new Pose2D(DistanceUnit.INCH, 96.0, 60, AngleUnit.DEGREES, 0);
//        public static final Position blueHiveSouth = new Position();
//        public static final Position blueHiveNorth = new Position();
    }
    public static class FlowerPositions {
        public static final Pose2D northFlower = new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0);
        public static final Pose2D eastFlower = new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0);
        public static final Pose2D southFlower = new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0);
        public static final Pose2D westFlower = new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0);
    }
    public static class StartingPositions {
        public static final Pose2D pose1 = new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0);
        public static final Pose2D pose2 = new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0);
        public static final Pose2D pose3 = new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0);
        public static final Pose2D pose4 = new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0);
    }
    public static class AutoPaths {
        public static class AutoOne {
            public static final Pose2D startPose = new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0);
            public static final Pose2D point1 = new Pose2D(DistanceUnit.INCH, -38, 0, AngleUnit.DEGREES, 0);
            public static final Pose2D point2 = new Pose2D(DistanceUnit.INCH, -42, 83, AngleUnit.DEGREES, 0);
        }
        public static class AutoTwo {
            public static final Pose2D startPose = new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0);
            public static final Pose2D point1 = new Pose2D(DistanceUnit.INCH, 48, 11, AngleUnit.DEGREES, 0);
//            public static final Pose2D point2 = new Pose2D(DistanceUnit.INCH, -42, , AngleUnit.DEGREES, 0);
        }
    }

}
