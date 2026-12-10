package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;

public class Configs {
    @Config
    public static final class DriveConfigs {
        public static class DrivePID {
            public static double driveP = 0.02;
            public static double driveI = 0;
            public static double driveD = 0;
        }
        public static class strafePID {
            public static double strafeP = 0.1;
            public static double strafeI = 0.0;
            public static double strafeD = 0;
        }

        public static class turnPID {
            public static double turnP = 0.008;
            public static double turnI = 0.001;
            public static double turnD = 0.0;
        }
        public static double shootingDriveDamp = 1;
    }
//    @Config
    public static final class IntakeConfigs {
        public static double loweredPosition = 0;
        public static double highPosition = 1;
        public static double openPosition = 1;
        public static double closedPosition = 0;
    }
    @Config
    public static class TurretConfigs {
        @Config
        public static class TurretPID {
            public static double turretP = 0.00749;//0085 , 0096
            public static double turretI = 0.00589;//0009 , 025
            public static double turretD = 0.000197;//0001 , 0096
            public static double positionTolerance = 0.5;
        }
        @Config
        public static class TurretFeedForward {
            public static double turretKs = 0.0005;
            public static double turretKv = 0.0001;
        }
        public static double manuelTurretAngle = 0;

    }
//    @Config
    public static final class ShooterConfigs {
        public static double shooterP = 0.004;//0.0002
        public static double shooterI = 0.05;
        public static double shooterKs = 0.001;
        public static  double shooterKv = 0.00057;//0.00056
        @Config
        public static final class Misc {
            public static double manualShooterVelocity = 1100;
            public static double restingVelocity = 500;
            public static double shooterTolerance = 10;
            public static double ballShootingThreshold = 3.5;
            public static double slewRate = 1000;
        }
    }
}