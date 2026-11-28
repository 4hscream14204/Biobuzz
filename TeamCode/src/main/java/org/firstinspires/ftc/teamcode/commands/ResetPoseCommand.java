package org.firstinspires.ftc.teamcode.commands;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.base.DataStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Chassis;
import org.screamrobotics.SuperSCREAMLib.command.CommandBase;
import org.screamrobotics.SuperSCREAMLib.gamepad.GamepadEx;

public class ResetPoseCommand extends CommandBase {
    Follower follower;
    HardwareMap hwMap;
    GamepadEx controller;
    Chassis chassis;
    public ResetPoseCommand(Follower m_follower, HardwareMap m_map, GamepadEx m_controller, Chassis m_chassis){
        follower = m_follower;
        hwMap = m_map;
        controller = m_controller;
        chassis = m_chassis;
    }

    @Override
    public void initialize(){


        follower.hold(DataStorage.position);
        follower.setPose(DataStorage.position);
        chassis.targetHeading = 0;
        follower = Constants.create(hwMap);

        follower.setPose(DataStorage.position);
        follower.hold(DataStorage.position);
        chassis.targetHeading = 0;

        controller.gamepad.rumble(800);
    }
}
