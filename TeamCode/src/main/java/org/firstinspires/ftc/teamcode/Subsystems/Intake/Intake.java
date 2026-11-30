package org.firstinspires.ftc.teamcode.Subsystems.Intake;

import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.arcrobotics.ftclib.command.SubsystemBase;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Configs;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Constants.IntakeConstants;

public class Intake extends SubsystemBase {
    private final DcMotorEx intakeMotor;
    private final DcMotorEx transferMotor;
    private final Servo lifterServo;

    private final Servo stopperServo;

    public Intake(HardwareMap hardwareMap) {
        intakeMotor = hardwareMap.get(DcMotorEx.class, IntakeConstants.intakeMotorId);
        intakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        transferMotor = hardwareMap.get(DcMotorEx.class, IntakeConstants.transferMotorId);
        transferMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        transferMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        lifterServo = hardwareMap.get(Servo.class, Constants.IntakeConstants.lifterServoId);
        lifterServo.setDirection(Servo.Direction.FORWARD);
        lifterServo.scaleRange(0, 1);
        lifterServo.getController().pwmEnable();

        stopperServo = hardwareMap.get(Servo.class, Constants.IntakeConstants.stopperServoId);
        stopperServo.setPosition(Configs.IntakeConfigs.closedPosition);
        stopperServo.setDirection(Servo.Direction.FORWARD);
        stopperServo.scaleRange(0.1, 0.3);
    }

    public void runIntake(double power) {
        intakeMotor.setPower(power);
        stopperServo.getController().pwmEnable();
    }
    public void runIntake() {
        intakeMotor.setPower(-0.8);
        stopperServo.getController().pwmEnable();
    }
    public void runTransfer(double power) {
        transferMotor.setPower(power);
    }
    public void runTransfer() {
        transferMotor.setPower(-0.8);
    }
    public void stopIntake() {
        intakeMotor.setPower(0);
    }
    public void stopTransfer() {
        transferMotor.setPower(0);
    }
    public void setPose(double pose) {
        lifterServo.setPosition(pose);
    }

    public void closeStopper() {
        stopperServo.setPosition(Configs.IntakeConfigs.closedPosition);
    }
    public void openStopper() {
        stopperServo.setPosition(Configs.IntakeConfigs.openPosition);
    }
    public double getStopperPosition() {
        return stopperServo.getPosition();
    }
    public boolean isStopperClosed() {
        return Math.abs(getStopperPosition() - Configs.IntakeConfigs.closedPosition) <= 1;
    }
    public boolean isStopperOpen() {
        return Math.abs(getStopperPosition() - Configs.IntakeConfigs.openPosition) <= 1;
    }
    public void lowerIntake() {
        lifterServo.setPosition(Configs.IntakeConfigs.loweredPosition);
        lifterServo.getController().pwmDisable();
    }
    public void liftIntake() {
        lifterServo.getController().pwmEnable();
        lifterServo.setPosition(Configs.IntakeConfigs.highPosition);

    }
    public double getLifterPosition() {
        return lifterServo.getPosition();
    }
    public boolean isIntakeLow() {
        return Math.abs(getLifterPosition() - Configs.IntakeConfigs.loweredPosition) <= 1;
    }
    public boolean isIntakeMid() {
        return Math.abs(getLifterPosition() - Configs.IntakeConfigs.midPosition) <= 1;
    }
    public boolean isIntakeHigh() {
        return Math.abs(getLifterPosition() - Configs.IntakeConfigs.highPosition) <= 1;
    }

    public void periodic(MultipleTelemetry m_telemetry) {
        m_telemetry.addData("I0 :----------INTAKE----------", "I");
        m_telemetry.addData("I0: Direction 1", intakeMotor.getDirection());
        m_telemetry.addData("I0: Power 1", intakeMotor.getPower());

        m_telemetry.addData("I1 :----------TRANSFER----------", "I");
        m_telemetry.addData("I1: Direction 1", intakeMotor.getDirection());
        m_telemetry.addData("I1: Power 1", intakeMotor.getPower());

        m_telemetry.addData("I2 :-------LIFTER-------", "I1");
        m_telemetry.addData("I2: Is Intake Low?", isIntakeLow());
        m_telemetry.addData("I2: Is Intake Mid?", isIntakeMid());
        m_telemetry.addData("I2: Is Intake High?", isIntakeHigh());
        m_telemetry.addData("I2: Lifter Position", getLifterPosition());

        m_telemetry.addData("I3 :-------STOPPER-------", "I2");
        m_telemetry.addData("I3: Stopper Position", getStopperPosition());
        m_telemetry.addData("I3: Is Stopper Closed?", isStopperClosed());
        m_telemetry.addData("I3: Is Stopper Open?", isStopperOpen());
    }

}