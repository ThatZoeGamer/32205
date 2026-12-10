package org.firstinspires.ftc.teamcode.Subsystems.Shooter;

import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.arcrobotics.ftclib.command.SubsystemBase;
import com.arcrobotics.ftclib.controller.wpilibcontroller.SimpleMotorFeedforward;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Configs.TurretConfigs;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Constants.TurretConstants;
import org.firstinspires.ftc.teamcode.Subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.Utilities.PIDController;

public class Turret extends SubsystemBase {
    private final PIDController turretController;
    private final SimpleMotorFeedforward turretFeedForward;
    private final DcMotorEx turretMotor;
    private final Drivetrain s_drivetrain;
    private double setpoint;
    public Turret(HardwareMap hardwareMap, Drivetrain drivetrain) {
        turretMotor = hardwareMap.get(DcMotorEx.class, TurretConstants.turretMotorId);
        s_drivetrain = drivetrain;
        turretController = new PIDController(
                TurretConfigs.TurretPID.turretP,
                TurretConfigs.TurretPID.turretI,
                TurretConfigs.TurretPID.turretD);
        turretFeedForward = new SimpleMotorFeedforward(
                TurretConfigs.TurretFeedForward.turretKs,
                0
        );
        turretController.disableContinuousInput();
        turretMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turretController.setTolerance(TurretConfigs.TurretPID.positionTolerance);
    }
    public void setSetpoint(double fieldSetpoint) {setpoint = wrapAngle(fieldSetpoint + s_drivetrain.getRawHeading());} //field-point to robot-point
    public double getSetpoint() {return setpoint;}
    public double getPosition() {return turretMotor.getCurrentPosition();}
    public boolean atSetpoint() {return Math.abs(getRobotRelativeSetpoint() - getRawTurretAngle()) <= TurretConfigs.TurretPID.positionTolerance;}
    public void zero() {
        turretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        setSetpoint(0.0);
    }
    public void stop() {turretMotor.setPower(0);}
    public double getRawTurretAngle() {
        double revI = getPosition()/(88.8 * (double) 55 / 8);
        return revI * 360;
    }
    public double getRobotRelativeSetpoint() {
        double max = TurretConstants.maxAngle;
        double min = TurretConstants.minAngle;
//        double variableMin = Math.max(min, min + s_drivetrain.getRawHeading());
//        double variableMax = Math.min(max, max - s_drivetrain.getRawHeading());
        return Math.max(Math.min((setpoint), max), min);
    }
    public double getRobotTurretAngle() {
        return wrapAngle(getRawTurretAngle());
    }
    public double wrapAngle(double angleD) {
        angleD = angleD % 360.0;
        if (angleD > 180.0) {angleD -= 360.0;}
        if (angleD < -180.0) {angleD += 360.0;}
        return angleD;
    }

    public void periodic(MultipleTelemetry m_telemetry) {
        turretController.setPID(TurretConfigs.TurretPID.turretP, TurretConfigs.TurretPID.turretI, TurretConfigs.TurretPID.turretD);
        turretMotor.setPower(turretController.calculate(getRobotTurretAngle(), getRobotRelativeSetpoint()) + turretFeedForward.calculate(getRobotRelativeSetpoint()));

        m_telemetry.addData("T :----------TURRET----------", "T");
        m_telemetry.addData("T: At Setpoint?", atSetpoint());
        m_telemetry.addData("T: Current Position", getPosition());
        m_telemetry.addData("T: Field Setpoint", getRobotRelativeSetpoint());
        m_telemetry.addData("T: Power Turret", turretMotor.getPower());
        m_telemetry.addData("T: Turret Angle", getRobotTurretAngle());
    }
}
