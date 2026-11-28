package org.firstinspires.ftc.teamcode.commands;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.base.RobotBase;
import org.firstinspires.ftc.teamcode.base.ZoneControl;
import org.screamrobotics.SuperSCREAMLib.command.CommandBase;

@Configurable
public class TurretDynamicVelocityCommand extends CommandBase {
    ZoneControl zoneControl;
    RobotBase robotBase;
    Follower follower;
    Pose targetTurretPose;

    Pose targetLaunchPose;

    double velocity;

    public static Pose cellPoseScoring = ZoneControl.CellPosition.SCORING.pose;
    //public static Pose cellPoseScoringRight = ZoneControl.CellPosition.SCORING.pose;
    public static Pose cellPoseAudience = ZoneControl.CellPosition.AUDIENCE.pose;
  //  public static Pose cellPoseAudienceRight = ZoneControl.CellPosition.AUDIENCE.pose;
    public static final Pose launchPose = new Pose(54, 86.5);

    public TurretDynamicVelocityCommand(ZoneControl m_zoneControl, RobotBase m_robotBase, Follower m_follower){
        zoneControl = m_zoneControl;
        robotBase = m_robotBase;
        follower = m_follower;
    }

    public TurretDynamicVelocityCommand(ZoneControl m_zoneControl, RobotBase m_robotBase, Follower m_follower, double velocity){
        zoneControl = m_zoneControl;
        robotBase = m_robotBase;
        follower = m_follower;
        this.velocity = velocity;
    }

    @Override
    public void initialize() {
        targetTurretPose = zoneControl.getCellPose();
    }

    @Override
    public void execute(){

        targetTurretPose = zoneControl.getCellPose();

        robotBase.turretSubsystem.setPositionDeg(robotBase.turretSubsystem.getTurretAngle(follower, targetTurretPose));
        //robotBase.launcherSubsystem.setVelocity(velocity);
        //robotBase.hoodSubsystem.setPosition(0.1889);
        robotBase.launcherSubsystem.setLaunchVelocity(follower.pose().distance(launchPose));
        robotBase.hoodSubsystem.autoSetPosition(follower.pose().distance(launchPose));
    }
}