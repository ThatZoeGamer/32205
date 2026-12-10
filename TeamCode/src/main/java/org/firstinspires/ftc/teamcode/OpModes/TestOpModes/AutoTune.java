package org.firstinspires.ftc.teamcode.OpModes.TestOpModes;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Commands.AimToHive;
import org.firstinspires.ftc.teamcode.Commands.AutoDrive;
import org.firstinspires.ftc.teamcode.Field;
import org.firstinspires.ftc.teamcode.Inventory;
import org.firstinspires.ftc.teamcode.Subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.Subsystems.Intake.Intake;
import org.firstinspires.ftc.teamcode.Subsystems.Odometry.Odometry;
import org.firstinspires.ftc.teamcode.Subsystems.Shooter.Shooter;
import org.firstinspires.ftc.teamcode.Field.AutoPaths.AutoOne;
import org.firstinspires.ftc.teamcode.Subsystems.Shooter.Turret;
import org.firstinspires.ftc.teamcode.Subsystems.Odometry.Limelight;

@com.qualcomm.robotcore.eventloop.opmode.Autonomous(name="Delta-Auto-Tune", group="Auto")
public class AutoTune extends LinearOpMode {
    private Intake s_intake;
    private Drivetrain s_drivetrain;
    private Shooter s_shooter;
    private Turret s_turret;
    private Limelight limelight;
    private MultipleTelemetry m_telemetry;
    private Odometry o_odometry;
    private Inventory inv;
    private boolean phaseInitialized = false;
    private final ElapsedTime phaseTimer = new ElapsedTime();
    int phase;

    @Override
    public void runOpMode() {
        VoltageSensor vs = hardwareMap.voltageSensor.iterator().next();
        m_telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        o_odometry = new Odometry(hardwareMap);

        s_drivetrain = new Drivetrain(hardwareMap, o_odometry);
        s_intake = new Intake(hardwareMap);
        s_turret = new Turret(hardwareMap, s_drivetrain);

        s_shooter = new Shooter(hardwareMap, vs);
        limelight = new Limelight(hardwareMap, m_telemetry);
        inv = new Inventory(new char[]{'P', 'P', 'P', 'P'}, s_shooter);

        AutoDrive auto = new AutoDrive(o_odometry, s_drivetrain);
        AimToHive aim = new AimToHive(o_odometry,s_drivetrain, s_turret, limelight);

        int phase = 0;
        waitForStart();

        o_odometry.setPose(Field.StartingPositions.pose1);
        s_turret.zero();
        phaseTimer.reset();

        while (opModeIsActive()) {
            this.phase = phase;
            switch (phase) {
                case 0:
                    if (!phaseInitialized) {
                        auto.init();
                        phaseInitialized = true;
                    }
                    aim.aim(Field.Hives.leftHive);
                    if (auto.isFinished()) {
                        phaseInitialized = false;
                        phase++;
                    }
                    break;
                case 1:
                    if (!phaseInitialized) {
                        auto.init();
                        phaseInitialized = true;
                    }
                    auto.drive(AutoOne.point2, m_telemetry, 0.3, 0.3);
                    if (auto.isFinished()) {
                        phaseInitialized = false;
                        phase++;
                    }
                    break;

                default:
                    s_drivetrain.stop();
                    break;
            }
            globalPeriodic();
        }
    }

    private void globalPeriodic() {
//        m_telemetry.addData("xError", Field.HivePositions.leftHive.getX());
        m_telemetry.addData("Phase ", phase);
        s_drivetrain.periodic();
        limelight.periodic(m_telemetry);
        o_odometry.periodic(m_telemetry);
        s_intake.periodic(m_telemetry);
        s_shooter.periodic(m_telemetry);
        s_turret.periodic(m_telemetry);
        inv.periodic(m_telemetry);
        m_telemetry.update();
    }
}
