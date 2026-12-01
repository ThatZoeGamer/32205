package org.firstinspires.ftc.teamcode.Subsystems.Shooter;

import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.arcrobotics.ftclib.command.SubsystemBase;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Configs.TurretConfigs;
import org.firstinspires.ftc.teamcode.Constants.TurretConstants;
import org.firstinspires.ftc.teamcode.Subsystems.Odometry;
import org.firstinspires.ftc.teamcode.Utilities.PIDController;

public class Turret extends SubsystemBase {
    private final PIDController turret;
    private final DcMotorEx turretMotor;

    public Turret(HardwareMap hardwareMap) {
        turretMotor = hardwareMap.get(DcMotorEx.class, TurretConstants.turretMotorId);
        turret = new PIDController(
                TurretConfigs.turretP,
                TurretConfigs.turretI,
                TurretConfigs.turretD);
        turretMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void setSetpoint(double desiredSetpoint) {
        double wrapped = wrapAngle(desiredSetpoint);
        double clamped = Math.max(Math.min(wrapped, TurretConstants.maxAngle), TurretConstants.minAngle);

        TurretConfigs.setpoint = clamped;
        turret.setSetpoint(clamped);
    }

    public double getSetpoint() {return TurretConfigs.setpoint;}

    public double getPosition() {return turretMotor.getCurrentPosition();}

    public boolean atSetpoint() {
        return Math.abs(TurretConfigs.setpoint - getRobotTurretAngle()) <= TurretConfigs.positionTolerance;
    }

    public void zero() {
        turretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        setSetpoint(0.0);
        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void stop() {turretMotor.setPower(0.0);}

    public double getRobotTurretAngle() {
        double rotations = getPosition() / (24 * 3.7 * 13.57);
        return rotations * 360.0;
    }

    public double wrapAngle(double angleD) {
        angleD = angleD % 360.0;

        if (angleD > 180.0) {
            angleD -= 360.0;
        }
        if (angleD < -180.0) {
            angleD += 360.0;
        }
        return angleD;
    }

    public void setTurretPosition(double desiredRobotRelativeAngle) {
        turret.setSetpoint(desiredRobotRelativeAngle);

        if (!atSetpoint()) {
            double currentAngle = getRobotTurretAngle();
            double power = turret.calculate(currentAngle);

            if ((currentAngle >= TurretConstants.maxAngle && power > 0) ||
                    (currentAngle <= TurretConstants.minAngle && power < 0)) {
                stopTurret();
            } else {
                turretMotor.setPower(power);
            }
        } else {
            stopTurret();
        }
    }

    public void stopTurret() {turretMotor.setPower(0);}

    public void periodic(MultipleTelemetry m_telemetry) {
        turret.setPID(TurretConfigs.turretP, TurretConfigs.turretI, TurretConfigs.turretD);
        setTurretPosition(getSetpoint());

        m_telemetry.addData("T :----------TURRET----------", "T");
        m_telemetry.addData("T: At setpoint?", atSetpoint());
        m_telemetry.addData("T: Current Position", turretMotor.getCurrentPosition());
        m_telemetry.addData("T: Setpoint", getSetpoint());
        m_telemetry.addData("T: Power Turret", turretMotor.getPower());
        m_telemetry.addData("T: Turret Angle", getRobotTurretAngle());
    }
}
