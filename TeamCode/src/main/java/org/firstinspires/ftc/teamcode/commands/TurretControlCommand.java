package org.firstinspires.ftc.teamcode.commands;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.base.RobotBase;
import org.firstinspires.ftc.teamcode.base.ZoneControl;
import org.screamrobotics.SuperSCREAMLib.command.CommandBase;

public class TurretControlCommand extends CommandBase {
    ZoneControl zoneControl;
    RobotBase robotBase;
    Follower follower;
    Pose targetPose;

    public final Pose cellPoseScoring = ZoneControl.CellPosition.SCORING.pose;
    public final Pose cellPoseAudience = ZoneControl.CellPosition.AUDIENCE.pose;
    public TurretControlCommand(ZoneControl m_zoneControl, RobotBase m_robotBase, Follower m_follower){
        zoneControl = m_zoneControl;
        robotBase = m_robotBase;
        follower = m_follower;
    }

    @Override
    public void execute(){
        if(zoneControl.getCell() == ZoneControl.Cell.AUDIENCE){
            targetPose = cellPoseAudience;
        }
        else if(zoneControl.getCell() == ZoneControl.Cell.SCORING){
            targetPose = cellPoseScoring;
        }
        else if(zoneControl.getCell() == ZoneControl.Cell.REDSCORINGRIGHT){
            targetPose = cellPoseAudience;
        }
        else{
            targetPose = cellPoseAudience;
        }

        robotBase.turretSubsystem.setPositionDeg(robotBase.turretSubsystem.getTurretAngle(follower, targetPose));
    }
}