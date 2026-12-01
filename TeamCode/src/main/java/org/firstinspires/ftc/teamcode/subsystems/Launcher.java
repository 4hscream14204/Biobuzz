package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.base.BiobuzzEnums;
import org.firstinspires.ftc.teamcode.base.DataStorage;
import org.screamrobotics.SuperSCREAMLib.controller.PIDFController;

import java.util.ArrayList;
import java.util.List;

@Configurable
public class Launcher{

    public DcMotorEx launcherMotor;
    public double dblTargetVel = 0;
    double maximum = 2700;
    double changeThresholdPower = 0.005;
    double changeThresholdVelocity = 3;
    int velStorageSize = 3;
    PIDFController launcherPIDF = new PIDFController(0.5,0,0,0.0004);
    List<Double> velStorage = new ArrayList<>();
    VoltageSensor voltageSensor;
    double voltage;
    double adjustedVelocity;
    double power;
    public static double proportional = 0.002;
    double error;
    double xSpeed;
    double ySpeed;
    Pose goalPose;
    double distance;
    double timeOfFlight;
    double timeOfFlightMultiplier = 0.003;
    Pose futurePose;
    double newDistance;

    double currentVelocity;

    public static double feedforwardIntercept = 0.87484135;
    public static double bangThreshold = 30;
    public static double feedforwardSlope = 0.00434553;

    public Launcher(DcMotorEx m_Launcher, VoltageSensor m_voltageSensor){
        launcherMotor = m_Launcher;
        launcherMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        launcherMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        launcherMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        voltageSensor = m_voltageSensor;

        for (int i = 0; i < velStorageSize; i++) {
            velStorage.add(0.0);
        }
    }

    public double calculatePower(double m_targetVelocity){
        currentVelocity = getVelocity();
        //BANG
        if((m_targetVelocity - currentVelocity) >= bangThreshold){
            power = 1;
            return power;
        }
        //FEEDFORWARD
        voltage = voltageSensor.getVoltage();
        double vout = ((feedforwardSlope * m_targetVelocity) + feedforwardIntercept);
        power = vout/voltage;
        //PROPORTIONAL
        error = m_targetVelocity - currentVelocity;
        power += (proportional * error);
        //check don't send higher than one
        if(power > 1){
            power = 1;
        }
        return power;
    }

    public void setPower(double power){
        if(Math.abs(power - launcherMotor.getPower()) > changeThresholdPower) {
            launcherMotor.setPower(power);
        }
    }

    public void setVelocity(double m_velocity) {
            dblTargetVel = m_velocity;
            setPower(calculatePower(dblTargetVel));
            velStorage.add(getVelocity());
            velStorage.remove(0);
            //dblTargetVel = m_velocity;
    }

    public void setVelocitySimple(double m_velocity) {
        if(Math.abs(m_velocity - launcherMotor.getVelocity()) > changeThresholdVelocity) {
            launcherMotor.setVelocity(m_velocity);
        }
    }

    /*public void setRPM(double m_RPM) {
        double m_RPMToVelocity = m_RPM / (6.28 * dblLaunchWheelRadius);
        launcherMotorLeft.setVelocity(m_RPMToVelocity);
    }*/

    public double getVelocity(){
        return launcherMotor.getVelocity();
    }

    /*public double getRPM() {
        return launcherMotorLeft.getVelocity() * (6.28 * dblLaunchWheelRadius);
    }*/

    public void setLaunchVelocity(double m_Distance) {
        double velocity = getLaunchVelocity(m_Distance);
        setVelocity(velocity);
    }

    public double getLaunchVelocity(double m_Distance){
        //return ((7.6943 * m_Distance) + 986.63);
        double unRoundedVelocity = ((4.3026 * m_Distance) + 1294.7);
        return ((Math.round(unRoundedVelocity / 20)) * 20);
    }

    public boolean isAtSpeed(){
        double averageSpeed = 0;
        int velStorageIndex = 0;

        for (int i = 0; i < velStorageSize; i++) {
            averageSpeed = averageSpeed + velStorage.get(velStorageIndex);
            velStorageIndex ++;
        }

        averageSpeed = averageSpeed / velStorageSize;

        return Math.abs((averageSpeed - dblTargetVel)) <= 20;
    }

    public double getDistance(Follower follower){
        //Goal Pose logic here
        xSpeed = follower.velocity().vx;
        ySpeed = follower.velocity().vy;
        distance = follower.pose().distance(goalPose);
        timeOfFlight = distance * timeOfFlightMultiplier;
        futurePose = new Pose((goalPose.x() - (xSpeed * timeOfFlight)), (goalPose.y() - (ySpeed * timeOfFlight)));
        newDistance = follower.pose().distance(futurePose);
        return newDistance;
    }

    public void setMaximum(double m_maximum){
        maximum = m_maximum;
    }
}
