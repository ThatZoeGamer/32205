package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;

public class Configs {
    @Config
    public static final class Toggles {
        public static boolean blueTeam = true;
        public static boolean compMode = false;
    }
    @Config
    public static final class DriveConfigs {
        public static double driveP = 0.039;
        public static double driveI = 0;
        public static double driveD = 0;
        public static double strafeP = 0.2;
        public static double strafeI = 0;
        public static double strafeD = 0;
        public static double turnP = 0.02;
        public static double turnI = 0.00;
        public static double turnD = 0.00;
    }
    @Config
    public static final class IntakeConfigs {
        public static double loweredPosition = 0;
        public static double midPosition = 0.6;
        public static double highPosition = 1;
        public static double openPosition = 1;
        public static double closedPosition = 0;
    }
    @Config
    public static final class TurretConfigs {
        public static double turretP = 0.01;
        public static double turretI = 0;
        public static double turretD = 0;
        public static double setpoint = 0;
        public static double positionTolerance = 1.0;

    }
    @Config
    public static final class ShooterConfigs {
        public static double shooterP = 0.00009;//0.000175
        public static double shooterI = 0.0;//0.000175
        public static double shooterKs = 0.0;
        public static  double shooterKv = 0.00077;//0.00076
        @Config
        public static final class Misc {
            public static double manualShooterVelocity = 699;
            public static double shooterTolerance = 20;
            public static double ballShootingThreshold = 2.7;
        }
    }
}
