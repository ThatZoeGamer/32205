package org.firstinspires.ftc.teamcode.Commands;

import static org.firstinspires.ftc.teamcode.Constants.ShooterConstants.limelightOffset;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Field;
import org.firstinspires.ftc.teamcode.Subsystems.Odometry;
import org.firstinspires.ftc.teamcode.Subsystems.Shooter.Turret;
import org.firstinspires.ftc.teamcode.Subsystems.Vision.Limelight;

public class AimToHive {
    private final Odometry odometry;
    private final Turret turret;
    private final Limelight limelight;
    public AimToHive(Odometry odometry, Turret turret, Limelight limelight) {
        this.odometry = odometry;
        this.turret = turret;
        this.limelight = limelight;
    }

    public void aim(Field.Hives hive) {
        if (limelight.tagFound()) {
            double distanceToHive = getDistanceToHive(hive);
            double correctionAngle = Math.toDegrees(
                    Math.atan2(limelightOffset, distanceToHive)
            );
            double correctedTx = Limelight.tX + correctionAngle;
            double targetTurretAngle = turret.getRobotTurretAngle() - correctedTx;

            turret.setSetpoint(targetTurretAngle);
        } else {
            turret.setSetpoint(odometry.getAngleToHive(hive));
        }
    }

    private double getDistanceToHive(Field.Hives hive) {
        Pose2D targetHivePose = (hive == Field.Hives.leftHive)
                ? Field.HivePositions.leftHive
                : Field.HivePositions.rightHive;
        Pose2D currentPose = odometry.getPose();

        double dx = targetHivePose.getX(DistanceUnit.INCH) - currentPose.getX(DistanceUnit.INCH);
        double dy = targetHivePose.getY(DistanceUnit.INCH) - currentPose.getY(DistanceUnit.INCH);

        return Math.hypot(dx, dy);
    }
}
