package org.firstinspires.ftc.teamcode.base;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.subsystems.Camera;
import org.firstinspires.ftc.teamcode.subsystems.Chassis;
import org.firstinspires.ftc.teamcode.subsystems.DeployableRamp;
import org.firstinspires.ftc.teamcode.subsystems.DistanceSensor;
import org.firstinspires.ftc.teamcode.subsystems.Hood;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.subsystems.TransferBlocker;

import java.util.List;

public class RobotBase {

    public Chassis chassisSubsystem;
    public Hood hoodSubsystem;
    public Intake intakeSubsystem;
    public Launcher launcherSubsystem;
    public Turret turretSubsystem;
    public TransferBlocker tranferBlockersubsystem;
    public List<VoltageSensor> voltageSensor;
    public VoltageSensor expansionHubVoltageSensor;

    public Camera cameraSubsystem;

    public DistanceSensor distanceSensorSubsystem;
    public DeployableRamp deployableRampSubsystem;

    public RobotBase(HardwareMap hwMap){
        voltageSensor = hwMap.getAll(VoltageSensor.class);

        expansionHubVoltageSensor = hwMap.get(VoltageSensor.class, "Expansion Hub 2");
        chassisSubsystem = new Chassis(
                hwMap.dcMotor.get("leftFront"),
                hwMap.dcMotor.get("rightFront"),
                hwMap.dcMotor.get("leftMiddle"),
                hwMap.dcMotor.get("rightMiddle"),
                hwMap.dcMotor.get("leftRear"),
                hwMap.dcMotor.get("rightRear")
        );
        hoodSubsystem = new Hood(
                hwMap.servo.get("hood")
        );
        intakeSubsystem = new Intake(
                hwMap.dcMotor.get("intake")
        );
        launcherSubsystem = new Launcher(
                hwMap.get(DcMotorEx.class, "launcher1"),
                expansionHubVoltageSensor
        );
        turretSubsystem = new Turret(
                hwMap.servo.get("turret1"),
                hwMap.servo.get("turret2")
        );
        tranferBlockersubsystem = new TransferBlocker(
                hwMap.servo.get("Tblocker")
        );

        //cameraSubsystem = new Camera(hwMap.get(WebcamName.class, "camera"));

        deployableRampSubsystem = new DeployableRamp(hwMap.servo.get("deployableRamp"));

        distanceSensorSubsystem = new DistanceSensor(hwMap.get(DigitalChannel.class, "distanceSensor1"), hwMap.get(DigitalChannel.class, "distanceSensor2"), hwMap.get(DigitalChannel.class, "distanceSensor3"));

        //cameraSubsystem = new Camera(hwMap.get(WebcamName.class, "camera"));
    }
}
