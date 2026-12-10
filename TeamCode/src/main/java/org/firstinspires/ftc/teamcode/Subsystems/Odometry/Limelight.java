package org.firstinspires.ftc.teamcode.Subsystems.Odometry;

import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

import java.util.List;

public class Limelight {
    private final Limelight3A limelight;
    public static double tY = 0;
    public static double tX = 0;
    public static double tagYaw = 0;
    public static double tagRoll = 0;
    public static double tagPitch = 0;
    public static boolean isHiveLifted = false;
    public static Pose3D botPose = null;

    public Limelight(HardwareMap hardwareMap, MultipleTelemetry telemetry) {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        telemetry.setMsTransmissionInterval(11);
        limelight.start();
    }
    public double getTargetRange() {
        double angleToGoalRadians = Math.toRadians(50.0 + tY);
        return (50.0 - 10.5) / Math.tan(angleToGoalRadians);
    }
    public Limelight3A getLimelight() {return limelight;}
    public boolean tagFound() {
        LLResult result = limelight.getLatestResult();
        return result != null && result.isValid();
    }

    public void periodic(MultipleTelemetry m_telemetry) {
        LLStatus status = limelight.getStatus();
        LLResult result = limelight.getLatestResult();

        m_telemetry.addData("LI :----------LIMELIGHT----------", "LI");
        if (status != null) {
            m_telemetry.addData("LI: Pipeline", "Index: %d, Type: %s", status.getPipelineIndex(), status.getPipelineType());
        }
        m_telemetry.addData("LI: TargetFound", tagFound());

        if (tagFound()) {
            tX = result.getTx();
            tY = result.getTy();
            botPose = result.getBotpose();

            List<LLResultTypes.FiducialResult> tags = result.getFiducialResults();
            if (tags != null && !tags.isEmpty()) {
                int liftedTags = 0;

                for (LLResultTypes.FiducialResult tag : tags) {
                    Pose3D tagPose = tag.getTargetPoseRobotSpace();
                    if (tagPose != null) {
                        tagRoll = tagPose.getOrientation().getRoll(AngleUnit.DEGREES);
                        tagPitch = tagPose.getOrientation().getPitch(AngleUnit.DEGREES);
                        tagYaw = tagPose.getOrientation().getYaw(AngleUnit.DEGREES);

                        if (Math.abs(tagRoll) < 90.0) {
                            liftedTags++;
                        }

                        m_telemetry.addData("LI: Tag " + tag.getFiducialId() + " Roll/Pitch", "%.1f / %.1f", tagRoll, tagPitch);
                    }
                }
                isHiveLifted = liftedTags > (tags.size() / 2.0);
            }

            m_telemetry.addData("LI: Is Cell Lifted", isHiveLifted);
            m_telemetry.addData("LI: Distance to tag", "%.2f", getTargetRange());
        } else {
            isHiveLifted = false;
        }
    }
}
