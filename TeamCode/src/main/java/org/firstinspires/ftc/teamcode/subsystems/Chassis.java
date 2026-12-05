package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.screamrobotics.SuperSCREAMLib.controller.PIDFController;

public class  Chassis {
    public DcMotor frontLeftMotor;
    public DcMotor frontRightMotor;
    DcMotor middleRightMotor;
    DcMotor middleLeftMotor;
    public DcMotor backLeftMotor;
    public DcMotor backRightMotor;

    double dblFrontLeftPower;
    double dblFrontRightPower;
    double dblBackLeftPower;
    double dblBackRightPower;
    public boolean bolFieldCentric = false;
    public double lastStickTime;

    public GoBildaPinpointDriver pinpoint;
    public double targetHeading;

    PIDFController driveHeadingControl = new PIDFController(0.8, 0, 0.08, 0.1);


    double leftStickX;
    double leftStickY;
    double rotationPower;
    double botHeading;
    double dblDenominator;
    public  Chassis (DcMotor m_frontLeftMotor , DcMotor m_frontRightMotor, DcMotor m_middleLeftMotor, DcMotor m_middleRightMotor, DcMotor m_backLeftMotor , DcMotor m_backRightMotor) {
        frontLeftMotor = m_frontLeftMotor;
        frontRightMotor = m_frontRightMotor;
        middleLeftMotor = m_middleLeftMotor;
        middleRightMotor = m_middleRightMotor;
        backLeftMotor = m_backLeftMotor;
        backRightMotor = m_backRightMotor;

        frontLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        middleLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        middleRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        frontRightMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        middleRightMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        backRightMotor.setDirection(DcMotorSimple.Direction.REVERSE);
    }
    public void driveAndHold(Gamepad m_gamepad, Follower m_follower, ElapsedTime timer) {
        double lY = -m_gamepad.left_stick_y * Math.abs(m_gamepad.left_stick_y);
        double lX = -m_gamepad.left_stick_x * Math.abs(m_gamepad.left_stick_x);
        double rX = -m_gamepad.right_stick_x * Math.abs(m_gamepad.right_stick_x);
        botHeading =  m_follower.pose().heading();
        if (Math.abs(m_gamepad.right_stick_x) > 0.05) {
            lastStickTime = timer.milliseconds();
        } else if (Math.abs(lastStickTime - timer.milliseconds()) < 500) {
            targetHeading = botHeading;
        } else if ((Math.abs(m_gamepad.left_stick_y) > 0.05) || (Math.abs(m_gamepad.left_stick_x) >0.05)){
            double m_deviation = AngleUnit.normalizeRadians(botHeading - targetHeading);
            rX= driveHeadingControl.calculate(m_deviation);
        }
        DrivePowers powers = ManualDrive.fieldCentric(
                lY,
                lX,
                rX,
                botHeading
        );
        ManualDrive.driveOrHold(m_follower, powers);
    }

    public void oldDrive (double m_leftStickX, double m_leftStickY, double m_rightStickX, boolean m_bolFieldCentric){
        leftStickY = (m_leftStickY * Math.abs(m_leftStickY));
        leftStickX = m_leftStickX * Math.abs(m_leftStickX);
        rotationPower = m_rightStickX * Math.abs(m_rightStickX);
        botHeading = 0/*pinpointDriver.getHeading(AngleUnit.RADIANS)*/;


        if(m_bolFieldCentric){
            double rotX = leftStickX * Math.cos(-botHeading) - leftStickY * Math.sin(-botHeading);
            double rotY = leftStickX * Math.sin(-botHeading) + leftStickY * Math.cos(-botHeading);

            dblDenominator = Math.max(Math.abs(rotY) + Math.abs(rotX) + Math.abs(rotationPower), 1);
            dblFrontLeftPower = (rotY + rotX + rotationPower) / dblDenominator;
            dblBackLeftPower = (rotY - rotX + rotationPower) / dblDenominator;
            dblFrontRightPower = (rotY - rotX - rotationPower) / dblDenominator;
            dblBackRightPower = (rotY + rotX - rotationPower) / dblDenominator;
        }
        else{
            dblDenominator = Math.max(Math.abs(leftStickY) + Math.abs(leftStickX) + Math.abs(rotationPower), 1);
            dblFrontLeftPower = (leftStickY + leftStickX + rotationPower) / dblDenominator;
            dblBackLeftPower = (leftStickY - leftStickX + rotationPower) / dblDenominator;
            dblFrontRightPower = (leftStickY - leftStickX - rotationPower) / dblDenominator;
            dblBackRightPower = (leftStickY + leftStickX - rotationPower) / dblDenominator;
        }
        frontLeftMotor.setPower(dblFrontLeftPower);
        frontRightMotor.setPower(dblFrontRightPower);
        middleLeftMotor.setPower(dblBackLeftPower);
        middleRightMotor.setPower(dblBackRightPower);
        backLeftMotor.setPower(dblBackLeftPower);
        backRightMotor.setPower(dblBackRightPower);
    }

    public void setTargetHeading(double degrees){
        targetHeading = Math.toRadians(degrees);
    }

    public void resetIMU() {
        pinpoint.setHeading(0, AngleUnit.DEGREES);
    }

}
