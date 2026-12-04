package org.firstinspires.ftc.teamcode.opmode.auto;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.skeletonarmy.marrow.zones.PolygonZone;

import org.firstinspires.ftc.teamcode.base.RobotBase;
import org.firstinspires.ftc.teamcode.base.ZoneControl;
import org.firstinspires.ftc.teamcode.commands.TransferBlockerCommand;
import org.firstinspires.ftc.teamcode.commands.TransferCommand;
import org.firstinspires.ftc.teamcode.commands.TurretDynamicVelocityCommand;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.TransferBlocker;
import org.screamrobotics.SuperSCREAMLib.command.CommandScheduler;
import org.screamrobotics.SuperSCREAMLib.command.FollowPathCommand;
import org.screamrobotics.SuperSCREAMLib.command.InstantCommand;
import org.screamrobotics.SuperSCREAMLib.command.SequentialCommandGroup;
import org.screamrobotics.SuperSCREAMLib.command.WaitCommand;
import org.screamrobotics.SuperSCREAMLib.command.WaitUntilCommand;

@Disabled
@Autonomous (name = "SoloAutoAround")
public class SoloAutoAround extends OpMode {
    Follower follower;
    PoseFactory poseFactory = PoseFactory.degrees();
    Path toGardenFast;
    Path toGardenSlow;
  //  Path lineUpToHive;
  //  Path goThroughHive;
 //   Path shootAfterHive;
    Path goToFirstFlower;
    Path collectFirstFlower;
    Path atFlower2;
    Path park;
    Path lineUpToPollen1;
    Path travelToPollen2;
    Path slowflower2;

    RobotBase robotBase;
    TurretDynamicVelocityCommand turretCommand;

    ZoneControl zoneControl;
    PolygonZone robotZone = new PolygonZone(18, 18);

    Pose start = poseFactory.of(37.0,6.1,180);
    Pose garden = poseFactory.of(23.4,6,180);
    Pose garden2 = poseFactory.of(9,6,180);
    //Pose shootFirstTime = poseFactory.of(57,121,180);
    Pose firstFlower = poseFactory.of(46,123,90);
    Pose goUpToPollen = poseFactory.of(46, 126, 90);
    Pose travleToFlowertwo = poseFactory.of(24,84,180);
    Pose secondFlower = poseFactory.of(18,48,180);
    Pose goUpToPollenTwo = poseFactory.of(12, 48, 180);

 //   Pose halfPark = poseFactory.of(9, 24, 90);
    Pose parking = poseFactory.of(9,95,90);

    SequentialCommandGroup commandGroup;
    @Override
    public void init(){
        CommandScheduler.getInstance().reset();
        follower = Constants.create(hardwareMap);
        toGardenFast = line(start,garden).linear(start,garden).with(Constants.foresightConfig.maxPathSpeed.at(0.2));
        toGardenSlow = line(garden,garden2).linear(garden,garden2).with(Constants.foresightConfig.maxPathSpeed.at(0.2));
        goToFirstFlower = line(garden2,firstFlower).linear(garden2,firstFlower);
        lineUpToPollen1 = line(firstFlower, goUpToPollen).linear(firstFlower, goUpToPollen).with(Constants.foresightConfig.maxPathSpeed.at(0.2));
        travelToPollen2 = line(goUpToPollen, travleToFlowertwo).constant(secondFlower).with(Constants.foresightConfig.maxPathSpeed.at(0.2));
        atFlower2 = line(travleToFlowertwo,secondFlower ).linear(secondFlower, travleToFlowertwo).with(Constants.foresightConfig.maxPathSpeed.at(1.0));
        slowflower2 = line(secondFlower,goUpToPollenTwo).constant(secondFlower);
        park = line(goUpToPollenTwo, parking).constant(parking);


        follower.setPose(start);

        robotBase = new RobotBase(hardwareMap);
        zoneControl = new ZoneControl(robotZone, follower);
        turretCommand = new TurretDynamicVelocityCommand(zoneControl, robotBase, follower);
        robotBase.hoodSubsystem.autoSetPosition(follower.pose().distance(zoneControl.getCellPose()));
        robotBase.turretSubsystem.setPositionDeg(robotBase.turretSubsystem.getTurretAngle(follower, zoneControl.getCellPose()));



        commandGroup = new SequentialCommandGroup(

                new WaitCommand(1000),
                //new InstantCommand(()->robotBase.intakeSubsystem.setPower(1)),
                //new WaitUntilCommand(() -> robotBase.launcherSubsystem.isAtSpeed()).withTimeout(500),
               // new TransferCommand(robotBase),
                new FollowPathCommand(follower,toGardenFast),
                new FollowPathCommand(follower,toGardenSlow),
                new FollowPathCommand(follower,goToFirstFlower)
               // new TransferBlockerCommand(robotBase, TransferBlocker.TransferBlockerPosition.STOP),
              /*  new FollowPathCommand(follower,lineUpToPollen1),
                new FollowPathCommand(follower, travelToPollen2),
               // new TransferCommand(robotBase),
               // new WaitCommand(1500),
                //new InstantCommand(() -> robotBase.deployableRampSubsystem.deploy()),
                new FollowPathCommand(follower,atFlower2),
                new FollowPathCommand(follower,slowflower2),
                //new WaitCommand(2000),
                new FollowPathCommand(follower,park)

              */




        );


    }

    @Override
    public void start(){
        CommandScheduler.getInstance().schedule(
                commandGroup
        );
       CommandScheduler.getInstance().schedule(turretCommand);

        CommandScheduler.getInstance().schedule(new TurretDynamicVelocityCommand(zoneControl, robotBase, follower));
    }

    @Override
    public void loop(){
        follower.update();
        zoneControl.updateRobotZone();
        CommandScheduler.getInstance().run();
        telemetry.addData("X: ", follower.pose().x());
        telemetry.addData("Y: ", follower.pose().y());
        telemetry.addData("Heading: ", follower.pose().heading());
        telemetry.update();
    }

}