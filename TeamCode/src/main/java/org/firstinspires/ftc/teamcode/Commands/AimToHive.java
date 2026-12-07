package org.firstinspires.ftc.teamcode.Commands;

import static org.firstinspires.ftc.teamcode.Constants.ShooterConstants.limelightOffset;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Field;
import org.firstinspires.ftc.teamcode.Subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.Subsystems.Odometry;
import org.firstinspires.ftc.teamcode.Subsystems.Shooter.Turret;
import org.firstinspires.ftc.teamcode.Subsystems.Vision.Limelight;

public class AimToHive {
    private final Odometry odometry;
    private final Turret turret;
    private final Limelight limelight;
    double TOF = 0.6    ;
    public AimToHive(Odometry odometry, Drivetrain drivetrain, Turret turret, Limelight limelight) {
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
            turret.setSetpoint(getAngleToHive(hive));
        }
    }
    public double getAngleToHive(Field.Hives hive) {
        Pose2D targetHivePose = (hive == Field.Hives.leftHive)
                ? Field.HivePositions.leftHive
                : Field.HivePositions.rightHive;
        Pose2D currentPose = odometry.getPose();

        double targetX = targetHivePose.getY(DistanceUnit.INCH) - (odometry.getVelY() * TOF);
        double targetY = targetHivePose.getX(DistanceUnit.INCH) - (odometry.getVelX() * TOF);

        double x = targetX - currentPose.getY(DistanceUnit.INCH);
        double y = targetY - currentPose.getX(DistanceUnit.INCH);

        return Math.toDegrees(Math.atan2(y, x));
    }
    public double getTargetVelocity(Field.Hives hive) {
        double x = getDistanceToHive(hive);
        return (0.000161248 * Math.pow(x, 4)) - (0.032574 * Math.pow(x, 3)) + (2.3374 * Math.pow(x, 2)) - (65.40814 * x) + 1661.48536;
    }
//    y=0.000161248x^{4}-0.032574x^{3}+2.3374x^{2}-65.40814x+ 1661.48536
    private double getDistanceToHive(Field.Hives hive) {
        Pose2D targetHivePose = (hive == Field.Hives.leftHive)
                ? Field.HivePositions.leftHive
                : Field.HivePositions.rightHive;
        Pose2D currentPose = odometry.getPose();

        double x = targetHivePose.getY(DistanceUnit.INCH) - (odometry.getVelY() * TOF) - currentPose.getY(DistanceUnit.INCH);
        double y = targetHivePose.getX(DistanceUnit.INCH) - (odometry.getVelX() * TOF) - currentPose.getX(DistanceUnit.INCH);

        return Math.hypot(x, y);
    }
}
