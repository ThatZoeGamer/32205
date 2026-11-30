package org.firstinspires.ftc.teamcode.Subsystems.Vision;


import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.Configs;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Field;
import org.firstinspires.ftc.vision.apriltag.AprilTagPoseFtc;
//import org.firstinspires.ftc.teamcode.Utilities.LimitedQueue;

import java.util.List;
public class Limelight {
    private int[] desiredTagID;
    public LLResultTypes.FiducialResult desiredTag;
    private final Limelight3A limelight;
    public boolean targetFound;
    public static double tY;
    public static double tX;
    public static double roll;
    public static double yaw;
    public static double pitch;
    public static Pose3D botPose;
    public Limelight(HardwareMap hardwareMap, MultipleTelemetry telemetry) {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        telemetry.setMsTransmissionInterval(11);
        limelight.start();
    }

    public double getTargetRange() {
        double angleToGoalRadians = Math.toRadians(50 + tY);
        return (50 - 10.5)/(Math.tan(angleToGoalRadians));
    }
    public Limelight3A getLimelight() {
        return limelight;
    }

    public double getYaw() {
        return yaw;
    }
    public double getPitch() {
        return pitch;
    }
    public double getRoll() {
        return roll;
    }
    public double getTx() {
        return tX;
    }
    public double getTy() {
        return tY;
    }

    public void periodic(MultipleTelemetry m_telemetry) {
//        refreshDesiredID();
        LLStatus status = limelight.getStatus();
        m_telemetry.addData("LI :----------LIMELIGHT----------", "LI");
        m_telemetry.addData("LI: Pipeline", "Index: %d, Type: %s", status.getPipelineIndex(), status.getPipelineType());
        m_telemetry.addData("LI: TargetFound", targetFound);
        m_telemetry.addData("LI: distance to tag", getTargetRange());

        targetFound = limelight.getLatestResult().isValid();
        tX = limelight.getLatestResult().getTx();
        tY = limelight.getLatestResult().getTy();
        botPose = limelight.getLatestResult().getBotpose();
        yaw = botPose.getOrientation().getYaw();
    }
}
