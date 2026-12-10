package org.firstinspires.ftc.teamcode.Subsystems;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.arcrobotics.ftclib.command.SubsystemBase;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.Configs;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Subsystems.Odometry.Odometry;

public class Drivetrain extends SubsystemBase {
    private final DcMotor frontLeft;
    private final DcMotor frontRight;
    private final DcMotor backLeft;
    private final DcMotor backRight;
    private final double yawOffset;
    private final Odometry odom;

    public Drivetrain(HardwareMap hardwaremap, Odometry odom) {
        frontLeft = hardwaremap.get(DcMotor.class, Constants.DrivetrainConstants.frontLeftMotor);
        frontRight = hardwaremap.get(DcMotor.class, Constants.DrivetrainConstants.frontRightMotor);
        backLeft = hardwaremap.get(DcMotor.class, Constants.DrivetrainConstants.backLeftMotor);
        backRight = hardwaremap.get(DcMotor.class, Constants.DrivetrainConstants.backRightMotor);
        this.odom = odom;

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        frontLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        yawOffset = odom.getPinHeading() - Constants.DrivetrainConstants.controlHubOffset;
    }

    public void drive(double driveY, double driveX, double rotation, boolean isShooting) {
        double botHeading = getHeading();
        double headingRadians = Math.toRadians(-botHeading);

        double sin = Math.sin(headingRadians);
        double cos = Math.cos(headingRadians);

        double fieldOrientedX = driveX * cos - driveY * sin * Constants.DrivetrainConstants.strafingBalancer;
        double fieldOrientedY = driveX * sin + driveY * cos;

        double denominator = Math.max(Math.abs(fieldOrientedY) + Math.abs(fieldOrientedX) + Math.abs(rotation), 1);

        double frontLeftPower = (fieldOrientedY + fieldOrientedX + rotation) / denominator;
        double frontRightPower = (fieldOrientedY - fieldOrientedX - rotation) / denominator;
        double backLeftPower = (fieldOrientedY - fieldOrientedX + rotation) / denominator;
        double backRightPower = (fieldOrientedY + fieldOrientedX - rotation) / denominator;

        double frontLeftOutput = isShooting? frontLeftPower * Configs.DriveConfigs.shootingDriveDamp : frontLeftPower;
        double frontRightOutput = isShooting? frontRightPower * Configs.DriveConfigs.shootingDriveDamp : frontRightPower;
        double backLeftOutput = isShooting? backLeftPower * Configs.DriveConfigs.shootingDriveDamp : backLeftPower;
        double backRightOutput = isShooting? backRightPower * Configs.DriveConfigs.shootingDriveDamp : backRightPower;

        frontLeft.setPower(frontLeftOutput);
        frontRight.setPower(frontRightOutput);
        backLeft.setPower(backLeftOutput);
        backRight.setPower(backRightOutput);
    }
    public double getRawHeading() {
        return odom.getPinHeading();
    }
    public double getHeading() {
        double heading = getRawHeading() - yawOffset;

        if (heading > 180) {
            heading -= 360;
        } else if (heading < -180) {
            heading += 360;
        }

        return heading;
    }
    public void stop() {
        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);
    }
    public void periodic(MultipleTelemetry telemetry) {
        telemetry.addData("D :----------DRIVETRAIN----------", "D");
        telemetry.addData("D: Robot Heading", getHeading());
        telemetry.addData("D: Raw Heading", getRawHeading());
    }
}