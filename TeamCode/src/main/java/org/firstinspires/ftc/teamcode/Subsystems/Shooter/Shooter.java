package org.firstinspires.ftc.teamcode.Subsystems.Shooter;

import static org.firstinspires.ftc.teamcode.Configs.ShooterConfigs.Misc.shooterTolerance;

import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.arcrobotics.ftclib.command.SubsystemBase;
import com.arcrobotics.ftclib.controller.wpilibcontroller.SimpleMotorFeedforward;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.Configs;
import org.firstinspires.ftc.teamcode.Configs.ShooterConfigs.Misc;
import org.firstinspires.ftc.teamcode.Constants.ShooterConstants;
import org.firstinspires.ftc.teamcode.Utilities.PIDController;
import org.firstinspires.ftc.teamcode.Utilities.SlewRateLimiter;


public class Shooter extends SubsystemBase {
    private final DcMotorEx motor;
    private final Servo hood;
    private final PIDController shooterController;
    private final SimpleMotorFeedforward shooterFF;
    private final SlewRateLimiter slewRamp = new SlewRateLimiter(4000);
    private double setpoint;
    private boolean currentState;
    private final VoltageSensor vs;

    public Shooter(HardwareMap hardwareMap, VoltageSensor voltageSensor) {
        vs = voltageSensor;
        motor = hardwareMap.get(DcMotorEx.class, ShooterConstants.shooterMotorId);
        hood = hardwareMap.get(Servo.class, ShooterConstants.hoodServoId);

        shooterController = new PIDController(Configs.ShooterConfigs.shooterP, Configs.ShooterConfigs.shooterI, 0);

        shooterFF = new SimpleMotorFeedforward(
                Configs.ShooterConfigs.shooterKs,
                Configs.ShooterConfigs.shooterKv);

        motor.setDirection(DcMotorSimple.Direction.FORWARD);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        hood.setDirection(Servo.Direction.FORWARD);
        hood.setPosition(0);
    }

    public void setSetpoint(double desiredSetpoint) {setpoint = desiredSetpoint;}
    public double getSetpoint() {return setpoint;}

    public boolean atSetpoint() {
        double targetSetpoint = setpoint;
        double tol = Math.abs(Misc.shooterTolerance);
        return Math.abs(targetSetpoint - motor.getVelocity()) <= tol;
    }

    public void runShooter(double desiredVelocity) {
        double v = motor.getVelocity();
        double targetTPS = slewRamp.calculate(desiredVelocity);

        if (Math.abs(desiredVelocity) < 200) {
            slewRamp.reset(v);
            motor.setPower(0);
            return;
        }

        if (Math.abs(targetTPS - v) < shooterTolerance) {
            shooterController.setI(Configs.ShooterConfigs.shooterI);
        } else {
            shooterController.setI(0);
            shooterController.reset();
        }

        double targetV = shooterController.calculate(v, targetTPS)
                + shooterFF.calculate(targetTPS);

        motor.setPower(targetV);
    }

    public double getCurrent() {return (motor.getCurrent(CurrentUnit.AMPS));}
    public boolean justShotBall() {
        if (!atSetpoint()) {
            currentState = false;
            return false;
        }

        boolean lastState = currentState;
        currentState = getCurrent() > Misc.ballShootingThreshold;
        return lastState && !currentState;
    }

    public void setHood(double angle) {
        hood.getController().setServoPosition(2, 0);
    }

    public void periodic(MultipleTelemetry m_telemetry) {
        shooterController.setPID(Configs.ShooterConfigs.shooterP, Configs.ShooterConfigs.shooterI, 0);
        runShooter(setpoint);

        m_telemetry.addData("S :----------SHOOTER----------", "S");
        m_telemetry.addData("S: Current", motor.getCurrent(CurrentUnit.AMPS));
        m_telemetry.addData("S: Setpoint", getSetpoint());
        m_telemetry.addData("S: TPS", motor.getVelocity());
        m_telemetry.addData("S: Power", motor.getPower());
        m_telemetry.addData("S: Voltage", vs.getVoltage() * motor.getPower());
    }
}
