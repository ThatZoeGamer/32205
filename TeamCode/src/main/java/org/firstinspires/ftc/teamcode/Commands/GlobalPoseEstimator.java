package org.firstinspires.ftc.teamcode.Commands;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Field;
import org.firstinspires.ftc.teamcode.Subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.Subsystems.Odometry.Limelight;
import org.firstinspires.ftc.teamcode.Subsystems.Odometry.Odometry;

public class GlobalPoseEstimator {
    Drivetrain d;
    Odometry o;
    Limelight l;
    Field.Hives hi;
    double x;
    double y;
    double h;
    public GlobalPoseEstimator(Drivetrain drivetrain, Odometry odometry, Limelight limelight, Field.Hives hive) {
        d = drivetrain;
        o = odometry;
        l = limelight;
        hi = hive;
    }

    public void update() {
        Pose2D hivePose = (hi == Field.Hives.leftHive) ? Field.HivePositions.leftHive : Field.HivePositions.rightHive;
        Pose2D pose = o.getPose();
        x = pose.getX(DistanceUnit.INCH);
        y = pose.getY(DistanceUnit.INCH);
        h = d.getRawHeading();

    }
}
