package org.firstinspires.ftc.teamcode;

public class Constants {

    public static final class DrivetrainConstants {
        public static final String frontLeftMotor = "frontLeft";
        public static final String frontRightMotor = "frontRight";
        public static final String backLeftMotor = "backLeft";
        public static final String backRightMotor = "backRight";
        public static final double strafingBalancer = 1.2;
        public static final double controlHubOffset =  90;
    }

    public static class IntakeConstants {
        public static String intakeMotorId = "intakeMotor";
        public static String transferMotorId = "transferMotor";
        public static final String stopperServoId = "stopperServo";
        public static final String lifterServoId = "lifterServo";
    }

    public static class ShooterConstants {
        public static final String shooterMotorId = "shooterMotor";
        public static final String hoodServoId = "hoodServo";
        public static final double limelightOffset = 2;
    }

    public static class TurretConstants {
        public static final String turretMotorId = "turretMotor";
        public static double minAngle = -90;
        public static double maxAngle = 90;
    }

}