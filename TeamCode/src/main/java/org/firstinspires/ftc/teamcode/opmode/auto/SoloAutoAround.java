package org.firstinspires.ftc.teamcode.opmode.auto;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.skeletonarmy.marrow.zones.PolygonZone;

import org.firstinspires.ftc.teamcode.base.RobotBase;
import org.firstinspires.ftc.teamcode.base.ZoneControl;
import org.firstinspires.ftc.teamcode.commands.TransferCommand;
import org.firstinspires.ftc.teamcode.commands.TurretDynamicVelocityCommand;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.DeployableRamp;
import org.firstinspires.ftc.teamcode.subsystems.TransferBlocker;
import org.screamrobotics.SuperSCREAMLib.command.CommandScheduler;
import org.screamrobotics.SuperSCREAMLib.command.FollowPathCommand;
import org.screamrobotics.SuperSCREAMLib.command.InstantCommand;
import org.screamrobotics.SuperSCREAMLib.command.SequentialCommandGroup;
import org.screamrobotics.SuperSCREAMLib.command.WaitCommand;


@Autonomous (name = "SoloAutoAround")
public class SoloAutoAround extends OpMode {
    PoseFactory posefactory  = PoseFactory.degrees();
    Pose start = posefactory.of(37.0, 6.1, 180);
    Pose preGarden = posefactory.of(23.4,6,180);
    Pose garden = posefactory.of(7.9,6,180);
    Pose firstFlower = posefactory.of(46,117.5,90);
    Pose controlPoint = posefactory.of(34,109,90);
    Pose intakeFlower1 = posefactory.of(46,124.8,90);
     Pose editFlower1 = posefactory.of(49,124.9,90);
    Pose travelToFlower2 = posefactory.of(24,84,180);
    Pose atFlower2 = posefactory.of(20,48,180);
    Pose intakeFlower2 = posefactory.of(13,48,180);
  //  Pose fixFlower2 =posefactory.of(13,49,180);
    Pose shoot2 = posefactory.of(46,120,180);

  // find pose for reverse from flower 2  Pose midPark = posefactory.of(26.4,60,180);
    Pose parking = posefactory.of(15, 91, 90);

    Follower follower;
    RobotBase robotBase;
    Path toGarden;
    Path gardenBrake;
    Path toFlower1;
    Path atFlower1;
    Path fixFlower;
    Path midFlower2;
    Path toFlower2;
    Path Flower2;
    Path editFlower2;


    Path shooting2;
    Path park;
    SequentialCommandGroup commandGroup;
    TurretDynamicVelocityCommand turretCommand;
    PolygonZone robotZone = new PolygonZone(18, 18);
    ZoneControl zoneControl;


    @Override
    public void init() {
        CommandScheduler.getInstance().reset();
        robotBase = new RobotBase(hardwareMap);
        follower = Constants.create(hardwareMap);
        zoneControl = new ZoneControl(robotZone, follower);
        robotBase.transferBlockerSubsystem.setPosition(TransferBlocker.TransferBlockerPosition.STOP);
        robotBase.deployableRampSubsystem.setPosition(DeployableRamp.DeployableRampPosition.AWAY);
        follower.setPose(start);
        toGarden = line(start, preGarden).constant(start).with(Constants.foresightConfig.maxPathSpeed.at(0.8));
        gardenBrake = line(preGarden, garden).constant(garden).with(Constants.foresightConfig.maxPathSpeed.at(0.2));
        toFlower1 = curve(garden,controlPoint,firstFlower).linear(garden,firstFlower).with(Constants.foresightConfig.maxPathSpeed.at(1.0));
        atFlower1 = line(firstFlower,intakeFlower1).constant(intakeFlower1).with(Constants.foresightConfig.maxPathSpeed.at(0.2));
        fixFlower = line(intakeFlower1,editFlower1).constant(intakeFlower1);
        toFlower2 = line(editFlower1, travelToFlower2).linear(editFlower1,travelToFlower2);
        midFlower2 = line(travelToFlower2, atFlower2).linear(travelToFlower2,atFlower2);
        Flower2 = line(atFlower2, intakeFlower2).constant(intakeFlower2).with(Constants.foresightConfig.maxPathSpeed.at(0.2));
     //   editFlower2 = line(intakeFlower2,fixFlower2).constant(intakeFlower2).with(Constants.foresightConfig.maxPathSpeed.at(2.0));
        shooting2 = line(intakeFlower2,shoot2).linear(intakeFlower2,shoot2).with(Constants.foresightConfig.maxPathSpeed.at(1.0));
        park = line(shoot2,parking).linear(shoot2,parking);

        zoneControl.updateRobotZone();
        robotBase.turretSubsystem.setPositionDeg(robotBase.turretSubsystem.getTurretAngle(follower, zoneControl.getCellPose()));
        robotBase.hoodSubsystem.autoSetPosition(follower.pose().distance(zoneControl.getCellPose()));
        turretCommand = new TurretDynamicVelocityCommand(zoneControl, robotBase, follower);

        commandGroup = new SequentialCommandGroup(

                new WaitCommand(2000),
                new TransferCommand(robotBase),
                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(-1)),
                new FollowPathCommand(follower, toGarden),
                new FollowPathCommand(follower, gardenBrake),
                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(-1)),
                new FollowPathCommand(follower, toFlower1),
          //      new WaitCommand(2000),
                new InstantCommand(()->robotBase.deployableRampSubsystem.deploy()),
                new WaitCommand(1500),
                new TransferCommand(robotBase),
               new InstantCommand(() -> robotBase.intakeSubsystem.setPower(-1)),
                new FollowPathCommand(follower, atFlower1),
                new WaitCommand(1000),
                new FollowPathCommand(follower,fixFlower),
                new WaitCommand(1000),
                new TransferCommand(robotBase),
                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(-1)),
                new InstantCommand(()->robotBase.deployableRampSubsystem.undeploy()),
                new FollowPathCommand(follower, toFlower2),
                //new WaitCommand(2000),
                new FollowPathCommand(follower, midFlower2),
                new InstantCommand(()->robotBase.deployableRampSubsystem.deploy()),
                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(-1)),
                new WaitCommand(800),
                new FollowPathCommand(follower, Flower2),
              //  new WaitCommand(2000),
              //  new FollowPathCommand(follower,editFlower2),
                new WaitCommand(1500),
                new FollowPathCommand(follower, shooting2),
                new InstantCommand(()->robotBase.deployableRampSubsystem.undeploy()),
                new TransferCommand(robotBase),
                new WaitCommand(1500),
                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(-1)),
                new FollowPathCommand(follower,park),
                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(0)),
               // new InstantCommand(() -> CommandScheduler.getInstance().cancel(turretCommand)),
                new InstantCommand(() -> robotBase.launcherSubsystem.setPower(0))




                /*  new WaitCommand(3000),
                new TransferCommand(robotBase),
                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(-1)),
                new FollowPathCommand(follower, path),
                new FollowPathCommand(follower, path2)

               */
        );
    }

    @Override
    public void start() {
        zoneControl.updateRobotZone();
        CommandScheduler.getInstance().schedule(
                commandGroup
        );
        CommandScheduler.getInstance().schedule(turretCommand);
    }

    @Override
    public void loop() {
        zoneControl.updateRobotZone();

        follower.update();
        CommandScheduler.getInstance().run();
        telemetry.addData("X: ", follower.pose().x());
        telemetry.addData("Y: ", follower.pose().y());
        telemetry . addData("heading",Math.toDegrees( follower.pose().heading()));
    }

    @Override
    public void stop() {

    }
}


