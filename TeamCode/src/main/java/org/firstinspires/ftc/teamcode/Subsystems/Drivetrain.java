package org.firstinspires.ftc.teamcode.Subsystems;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.arcrobotics.ftclib.command.SubsystemBase;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import com.qualcomm.hardware.bosch.BHI260IMU;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.Constants;

public class Drivetrain extends SubsystemBase {
    private final DcMotor frontLeft;
    private final DcMotor frontRight;
    private final DcMotor backLeft;
    private final DcMotor backRight;

    private double yawOffset;
    private double targetHeading = 0;

    private final Odometry odom;

    public Drivetrain(HardwareMap hardwaremap) {
        frontLeft = hardwaremap.get(DcMotor.class, Constants.DrivetrainConstants.frontLeftMotor);
        frontRight = hardwaremap.get(DcMotor.class, Constants.DrivetrainConstants.frontRightMotor);
        backLeft = hardwaremap.get(DcMotor.class, Constants.DrivetrainConstants.backLeftMotor);
        backRight = hardwaremap.get(DcMotor.class, Constants.DrivetrainConstants.backRightMotor);
        odom = new Odometry(hardwaremap);
//        DcMotor.ZeroPowerBehavior
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        frontLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        yawOffset = odom.getPinHeading() - Constants.DrivetrainConstants.controlHubOffset;
        targetHeading = getHeading();

        yawOffset = odom.getPinHeading() - Constants.DrivetrainConstants.controlHubOffset;
    }

    public void drive(double driveX, double driveY, double rotation) {

        double botHeading = getHeading();
        double headingRadians = Math.toRadians(botHeading);

        double sin = Math.sin(-headingRadians);
        double cos = Math.cos(-headingRadians);

        double fieldOrientedX = driveX * cos - driveY * sin * Constants.DrivetrainConstants.strafingBalancer;
        double fieldOrientedY = driveX * sin + driveY * cos;

//        fieldOrientedX *= Constants.DrivetrainConstants.strafingBalancer;

        double denominator = Math.max(Math.abs(fieldOrientedY) + Math.abs(fieldOrientedX) + Math.abs(rotation), 1);

        double frontLeftPower = (fieldOrientedY + fieldOrientedX + rotation) / denominator;
        double frontRightPower = (fieldOrientedY - fieldOrientedX - rotation) / denominator;
        double backLeftPower = (fieldOrientedY - fieldOrientedX + rotation) / denominator;
        double backRightPower = (fieldOrientedY + fieldOrientedX - rotation) / denominator;

        frontLeft.setPower(frontLeftPower);
        frontRight.setPower(frontRightPower);
        backLeft.setPower(backLeftPower);
        backRight.setPower(backRightPower);
    }

    public void drive(double driveX, double driveY, double turnX, double turnY) {
        double botHeading = getHeading();

        // 1. Check if the right stick is pushed past a deadzone (e.g., 0.2)
        double stickMagnitude = Math.hypot(turnX, turnY);
        if (stickMagnitude > 0.2) {
            // atan2(y, x) gives 0° for Right, 90° for Up, -90° for Down, ±180° for Left.
            // Subtracting 90° shifts 0° to be "Up" (pointing straight away from you).
            targetHeading = Math.toDegrees(Math.atan2(turnY, turnX)) - 90;
        }

        // 2. Calculate the shortest angular distance to the target heading
        double headingError = normalizeAngle(targetHeading - botHeading);

        // 3. Proportional control: converts angle error into rotation power
        // Tune kP (start around 0.015 to 0.03). Higher = faster snap, too high = oscillation/wobble.
        double kP = 0.02;
        double rotation = headingError * kP;

        // 4. Standard Field-Oriented Math
        double headingRadians = Math.toRadians(botHeading);
        double sin = Math.sin(-headingRadians);
        double cos = Math.cos(-headingRadians);

        double fieldOrientedX = (driveX * cos - driveY * sin) * Constants.DrivetrainConstants.strafingBalancer;
        double fieldOrientedY = driveX * sin + driveY * cos;

        double denominator = Math.max(Math.abs(fieldOrientedY) + Math.abs(fieldOrientedX) + Math.abs(rotation), 1);
        double frontLeftPower = (fieldOrientedY + fieldOrientedX + rotation) / denominator;
        double frontRightPower = (fieldOrientedY - fieldOrientedX - rotation) / denominator;
        double backLeftPower = (fieldOrientedY - fieldOrientedX + rotation) / denominator;
        double backRightPower = (fieldOrientedY + fieldOrientedX - rotation) / denominator;

        frontLeft.setPower(frontLeftPower);
        frontRight.setPower(frontRightPower);
        backLeft.setPower(backLeftPower);
        backRight.setPower(backRightPower);
    }
    private double normalizeAngle(double angle) {
        while (angle > 180) angle -= 360;
        while (angle < -180) angle += 360;
        return angle;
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

    public void resetYaw() {
        yawOffset = getRawHeading() - Constants.DrivetrainConstants.controlHubOffset;
        targetHeading = getHeading(); // Prevents the robot from violently spinning when you reset yaw
    }
    public void stop() {
        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);
    }

    public void periodic(MultipleTelemetry telemetry) {
        telemetry.addData("D :----------DRIVETRAIN----------", "D");
        telemetry.addData("D: Target Heading", targetHeading);
    }
}