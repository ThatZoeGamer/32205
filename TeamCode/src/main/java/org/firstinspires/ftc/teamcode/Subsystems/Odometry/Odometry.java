package org.firstinspires.ftc.teamcode.Subsystems.Odometry;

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
    public Odometry (HardwareMap hardwareMap){
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        configurePinpoint();
    }
    public void resetPosition(Pose2D zeroPos) {
        pinpoint.setPosition(zeroPos);
//        double headingRad = pinpoint.getPosition().getHeading(AngleUnit.RADIANS);
//        double headingDeg = pinpoint.getPosition().getHeading(AngleUnit.DEGREES);
//
//        double cos = Math.abs(Math.cos(headingRad));
//        double sin = Math.abs(Math.sin(headingRad));
//
//        double centerX = (zeroPos.getX(DistanceUnit.INCH) * cos) + (zeroPos.getY(DistanceUnit.INCH) * sin);
//        double centerY = (zeroPos.getX(DistanceUnit.INCH) * sin) + (zeroPos.getY(DistanceUnit.INCH) * cos);
//
//        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, centerX, centerY, AngleUnit.DEGREES, headingDeg));
    }
    public void zero() {
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0 ,0, AngleUnit.DEGREES, pinpoint.getPosition().getHeading(AngleUnit.DEGREES)));
        pinpoint.update();
    }
    public void resetHeading() {
        pinpoint.setHeading(0, AngleUnit.DEGREES);
        pinpoint.update();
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
    public double getPinHeading() {
        return pinpoint.getPosition().getHeading(AngleUnit.DEGREES);
    }
    public void configurePinpoint(){
        pinpoint.setOffsets(0, -1, DistanceUnit.INCH); //0, -1
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);
        pinpoint.resetPosAndIMU();
        pinpoint.update();
    }
    public void setupStartPose(Pose2D startPose) {
        pinpoint.setPosition(startPose);
        pinpoint.update();
    }

    public void periodic(MultipleTelemetry m_telemetry) {
        pinpoint.update();
        Pose2D pose2D = pinpoint.getPosition();

        m_telemetry.addData("O :----------ODOMETRY----------", "O");
        m_telemetry.addData("O: X coordinate (IN): ", pose2D.getX(DistanceUnit.INCH));
        m_telemetry.addData("O: Y coordinate (IN): ", pose2D.getY(DistanceUnit.INCH));
        m_telemetry.addData("O: X velocity coordinate (IN): ", getVelX());
        m_telemetry.addData("O: Y velocity coordinate (IN): ", getVelY());
        m_telemetry.addData("O: Pinpoint Heading (DEGREES): ", -pose2D.getHeading(AngleUnit.DEGREES));
    }
}
