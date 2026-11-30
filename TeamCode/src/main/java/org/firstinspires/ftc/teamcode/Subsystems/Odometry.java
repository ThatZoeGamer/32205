package org.firstinspires.ftc.teamcode.Subsystems;

import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.arcrobotics.ftclib.command.SubsystemBase;
import com.bylazar.ftcontrol.panels.json.Pose;
import com.bylazar.ftcontrol.panels.plugins.html.primitives.P;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Configs;

import java.util.LinkedHashMap;
import java.util.Map;

public class Odometry extends SubsystemBase {
    GoBildaPinpointDriver pinpoint;

    public Odometry (HardwareMap hardwareMap){
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        configurePinpoint();
        resetPosition();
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
    public void setPose(Pose2D newPose) {
        pinpoint.setPosition(newPose);
        pinpoint.update();
    }

    public double getPinHeading() {
        return pinpoint.getPosition().getHeading(AngleUnit.DEGREES);
    }

    public void periodic(MultipleTelemetry m_telemetry) {
        pinpoint.update();
        Pose2D pose2D = pinpoint.getPosition();

        m_telemetry.addData("O :----------ODOMETRY----------", "O");
        m_telemetry.addData("O: X coordinate (IN): ", pose2D.getX(DistanceUnit.INCH));
        m_telemetry.addData("O: Y coordinate (IN): ", pose2D.getY(DistanceUnit.INCH));
        m_telemetry.addData("O: Pinpoint Heading (DEGREES): ", pose2D.getHeading(AngleUnit.DEGREES));
    }
    public void configurePinpoint(){
        pinpoint.setOffsets(0, 0, DistanceUnit.INCH);
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.REVERSED,
                GoBildaPinpointDriver.EncoderDirection.REVERSED);
        pinpoint.resetPosAndIMU();
    }
}
