package org.firstinspires.ftc.teamcode.OpModes.Teleop;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.arcrobotics.ftclib.gamepad.GamepadEx;
import com.arcrobotics.ftclib.gamepad.GamepadKeys;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.Commands.AimToHive;
import org.firstinspires.ftc.teamcode.Configs;
import org.firstinspires.ftc.teamcode.Field;
import org.firstinspires.ftc.teamcode.Inventory;
import org.firstinspires.ftc.teamcode.Subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.Subsystems.Intake.Intake;
import org.firstinspires.ftc.teamcode.Subsystems.Odometry.Odometry;
import org.firstinspires.ftc.teamcode.Subsystems.Shooter.Shooter;
import org.firstinspires.ftc.teamcode.Subsystems.Shooter.Turret;
import org.firstinspires.ftc.teamcode.Subsystems.Odometry.Limelight;

@TeleOp(name="Delta-Blue", group="Teleop")
public class TeleopBlue extends LinearOpMode {
    GamepadEx d_gamepad;
    GamepadEx o_gamepad;
    Inventory inventory;
    Intake s_intake;
    Drivetrain s_drivetrain;
    Limelight s_limelight;
    Shooter s_shooter;
    Turret s_turret;
    MultipleTelemetry m_telemetry;
    Odometry o_odometry;
    VoltageSensor vs;
    AimToHive aim;
    Field.Hives currentHive;
    double netIntakePower;
    double shooterSpeed;
    boolean isShooting = false;

    @Override
    public void runOpMode() {
        vs = hardwareMap.voltageSensor.iterator().next();
        d_gamepad = new GamepadEx(gamepad1);
        o_gamepad = new GamepadEx(gamepad2);

        m_telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        o_odometry = new Odometry(hardwareMap);

        s_drivetrain = new Drivetrain(hardwareMap, o_odometry);
        s_limelight = new Limelight(hardwareMap, m_telemetry);
        s_intake = new Intake(hardwareMap);
        s_turret = new Turret(hardwareMap, s_drivetrain);
        s_shooter = new Shooter(hardwareMap, vs);
        inventory = new Inventory(new char[] {'n','n','n','n'}, s_shooter);
        aim = new AimToHive(o_odometry, s_drivetrain, s_turret, s_limelight);

        currentHive = Field.Hives.leftHive;
        shooterSpeed = 1000;

        s_turret.zero();
        o_odometry.setupStartPose(Field.ZeroPositions.BottomLeft);
        updatePipeline();

        waitForStart();

        while (opModeIsActive()) {
            globalPeriodic();
            driverBinds();
            operatorBinds();

            s_drivetrain.drive(
                    d_gamepad.getLeftX(),
                    -d_gamepad.getLeftY(),
                    d_gamepad.getRightX(),
                    isShooting
            );

            netIntakePower = d_gamepad.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER)
                    - d_gamepad.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER);

            s_intake.runIntake(netIntakePower);

            if (d_gamepad.isDown(GamepadKeys.Button.LEFT_BUMPER)) {
                if (d_gamepad.isDown(GamepadKeys.Button.A)) {
                    s_intake.runTransfer(1);
                } else {
                    s_intake.runTransfer(-1);
                }
            } else {
//                s_intake.closeStopper();
                s_intake.stopTransfer();
            }

//            aim.aim(currentHive);
            s_turret.setSetpoint(Configs.TurretConfigs.manuelTurretAngle);


            if (d_gamepad.isDown(GamepadKeys.Button.RIGHT_BUMPER)) {
//                s_shooter.setSetpoint(Configs.ShooterConfigs.Misc.manualShooterVelocity);
                s_shooter.setSetpoint(aim.getTargetVelocity(currentHive));
                isShooting = true;
            } else {
                s_shooter.setSetpoint(Configs.ShooterConfigs.Misc.restingVelocity);
                isShooting = false;
            }
        }
    }

    public void globalPeriodic() {
        s_drivetrain.periodic(m_telemetry);
        s_limelight.periodic(m_telemetry);
        s_turret.periodic(m_telemetry);
        s_intake.periodic(m_telemetry);
        s_shooter.periodic(m_telemetry);
        o_odometry.periodic(m_telemetry);
        inventory.periodic(m_telemetry);
        m_telemetry.update();
    }

    public void driverBinds() {
        d_gamepad.readButtons();
        if (d_gamepad.wasJustPressed(GamepadKeys.Button.X)) {o_odometry.resetHeading();}
        if (d_gamepad.wasJustPressed(GamepadKeys.Button.DPAD_LEFT)) {o_odometry.setupStartPose(Field.ZeroPositions.BottomLeft);}

        //temp
//        if (d_gamepad.isDown(GamepadKeys.Button.Y)) {shooterSpeed++;}
//        if (d_gamepad.isDown(GamepadKeys.Button.A)) {shooterSpeed--;}
    }

    public void operatorBinds() {
        o_gamepad.readButtons();
        if (o_gamepad.wasJustPressed(GamepadKeys.Button.DPAD_LEFT)) {o_odometry.resetPosition(Field.ZeroPositions.BottomLeft);}
        if (o_gamepad.wasJustPressed(GamepadKeys.Button.DPAD_RIGHT)) {o_odometry.resetPosition(Field.ZeroPositions.BottomRight);}
//        if (o_gamepad.wasJustPressed(GamepadKeys.Button.DPAD_LEFT)) {s_intake.liftIntake();}
//        if (o_gamepad.wasJustPressed(GamepadKeys.Button.DPAD_RIGHT)) {s_intake.lowerIntake();}
//        if (o_gamepad.wasJustPressed(GamepadKeys.Button.DPAD_UP)) {shooterSpeed++;}
//        if (o_gamepad.wasJustPressed(GamepadKeys.Button.DPAD_DOWN)) {shooterSpeed--;}
        if (o_gamepad.isDown(GamepadKeys.Button.B)) {
            currentHive = Field.Hives.rightHive;
            updatePipeline();
        }
        if (o_gamepad.isDown(GamepadKeys.Button.X)) {
            currentHive = Field.Hives.leftHive;
            updatePipeline();
        }
    }

    public void updatePipeline() {
        if (currentHive.equals(Field.Hives.leftHive)) {
            s_limelight.getLimelight().pipelineSwitch(3);
        } else {
            s_limelight.getLimelight().pipelineSwitch(1);
        }
    }
}
