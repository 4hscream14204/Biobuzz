package org.firstinspires.ftc.teamcode.commands;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.screamrobotics.SuperSCREAMLib.command.CommandBase;
import org.screamrobotics.SuperSCREAMLib.gamepad.GamepadEx;

public class ResetPoseCommand extends CommandBase {
    Follower follower;
    HardwareMap hwMap;
    GamepadEx controller;
    public ResetPoseCommand(Follower m_follower, HardwareMap m_map, GamepadEx m_controller){
        follower = m_follower;
        hwMap = m_map;
        controller = m_controller;
    }

    @Override
    public void initialize(){

        Pose startPose = new Pose(6.8, 134.3, 0);
        follower.hold(startPose);
        follower.setPose(startPose);
        follower = Constants.create(hwMap);

        follower.setPose(startPose);
        follower.hold(startPose);

        controller.gamepad.rumble(800);
    }
}
