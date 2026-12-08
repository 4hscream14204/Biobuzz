package org.firstinspires.ftc.teamcode.opmode.auto;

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

@Autonomous (name = "Collab Right Auto")
public class CollabRightAuto extends OpMode {
    PoseFactory posefactory  = PoseFactory.degrees();
    Pose start = posefactory.of(37.0, 6.1, 180);
    Pose preGarden = posefactory.of(23.4,6,180);
    Pose garden = posefactory.of(7.9,6,180);
    Pose launch = posefactory.of(54,14.6,180);
    Pose halfFlower = posefactory.of(23,46.5,180);
    Pose flower = posefactory.of(13.8,46.7,180);
    Pose launch2 = posefactory.of(54,14.6,180);
    Pose midPark = posefactory.of(26.4,60,270);
    Pose park = posefactory.of(15, 91, 270);
    Follower follower;
    RobotBase robotBase;
    Path toGarden;
    Path gardenBrake;
    Path toLaunch;
    Path frontFlower;
    Path toFlower;
    Path toLaunchTwo;
    Path toPark;
    Path atPark;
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
        toLaunch = line(garden, launch).constant(launch).with(Constants.foresightConfig.maxPathSpeed.at(1.0));
        frontFlower = line(launch, halfFlower).constant(halfFlower).with(Constants.foresightConfig.maxPathSpeed.at(1.0));
        toFlower = line(halfFlower, flower).constant(flower).with(Constants.foresightConfig.maxPathSpeed.at(0.2));
        toLaunchTwo = line(flower, launch2).constant(flower).with(Constants.foresightConfig.maxPathSpeed.at(1.0));
        toPark = line(launch2,midPark).linear( launch2,midPark).with(Constants.foresightConfig.maxPathSpeed.at(1.0));
        atPark = line(midPark,park).constant(park);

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
                new FollowPathCommand(follower, toLaunch),
                new WaitCommand(1500),
                new TransferCommand(robotBase),
                new FollowPathCommand(follower, frontFlower),
                new InstantCommand(()->robotBase.deployableRampSubsystem.deploy()),
                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(-1)),
                new WaitCommand(500),
                new FollowPathCommand(follower, toFlower),
                new WaitCommand(1000),
                new FollowPathCommand(follower, toLaunchTwo),
                new WaitCommand(15000),
                new TransferCommand(robotBase),
                //new FollowPathCommand(follower, toPark),
                new FollowPathCommand(follower, atPark),
                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(0)),
                new InstantCommand(() -> CommandScheduler.getInstance().cancel(turretCommand)),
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


