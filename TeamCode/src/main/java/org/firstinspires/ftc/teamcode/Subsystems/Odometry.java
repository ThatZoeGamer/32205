package org.firstinspires.ftc.teamcode.Subsystems;

import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.arcrobotics.ftclib.command.SubsystemBase;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Field;

public class Odometry extends SubsystemBase {
    GoBildaPinpointDriver pinpoint;
    double TOF = 0.2;
    public Odometry (HardwareMap hardwareMap){
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        configurePinpoint();
    }
    public void resetPosition() {
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0 ,0, AngleUnit.DEGREES, getPinHeading()));
    }
    public void resetHeading() {
        pinpoint.setHeading(0, AngleUnit.DEGREES);
    }

    public Pose2D getPose() {
        return pinpoint.getPosition();
    }
    public double getVelX() {
        return pinpoint.getVelX(DistanceUnit.INCH);
    }
    public double getVelY() {
        return pinpoint.getVelY(DistanceUnit.INCH);
    }
    public void setPose(Pose2D newPose) {
        pinpoint.setPosition(newPose);
        pinpoint.update();
    }
    public double getAngleToHive(Field.Hives hive) {
        Pose2D targetHivePose = (hive == Field.Hives.leftHive)
                ? Field.HivePositions.leftHive
                : Field.HivePositions.rightHive;
        Pose2D currentPose = getPose();

        double targetX = targetHivePose.getX(DistanceUnit.INCH) - (getVelX() * TOF);
        double targetY = targetHivePose.getY(DistanceUnit.INCH) - (getVelY() * TOF);

        double xError = targetX - currentPose.getX(DistanceUnit.INCH);
        double yError = targetY - currentPose.getY(DistanceUnit.INCH);

        double fieldAngleDeg = Math.toDegrees(Math.atan2(yError, xError));
        return fieldAngleDeg - getPinHeading();
    }
    public double getPinHeading() {
        return pinpoint.getPosition().getHeading(AngleUnit.DEGREES);
    }
    public void configurePinpoint(){
        pinpoint.setOffsets(0, 0, DistanceUnit.INCH);
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.REVERSED,
                GoBildaPinpointDriver.EncoderDirection.REVERSED);
        pinpoint.resetPosAndIMU();
    }

    public void periodic(MultipleTelemetry m_telemetry) {
        pinpoint.update();
        Pose2D pose2D = pinpoint.getPosition();

        m_telemetry.addData("O :----------ODOMETRY----------", "O");
        m_telemetry.addData("O: X coordinate (IN): ", pose2D.getX(DistanceUnit.INCH));
        m_telemetry.addData("O: Y coordinate (IN): ", pose2D.getY(DistanceUnit.INCH));
        m_telemetry.addData("O: Pinpoint Heading (DEGREES): ", pose2D.getHeading(AngleUnit.DEGREES));
    }
}
