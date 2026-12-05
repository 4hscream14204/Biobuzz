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

@Autonomous (name = "Collab Left Auto")
public class CollabLeftAuto extends OpMode {
    PoseFactory posefactory  = PoseFactory.degrees();
    Pose start = posefactory.of(27.6, 134.1, 0);
    Pose launch = posefactory.of(44.7,118.1,90);
    Pose flower = posefactory.of(44.7,125.4,90);
    Pose shake = posefactory.of(44.5,125.4,90);
    Pose park = posefactory.of(8, 120, 0);
    Follower follower;
    RobotBase robotBase;
    Path toLaunch;
    Path toFlower;
    Path toShake;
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
        toLaunch = line(start, launch).linear(start,launch).with(Constants.foresightConfig.maxPathSpeed.at(0.8));
        toFlower = line(launch, flower).constant(launch).with(Constants.foresightConfig.maxPathSpeed.at(0.2));
        toShake = line(flower, shake).constant(flower).with(Constants.foresightConfig.maxPathSpeed.at(0.2));
        atPark = line(shake,park).linear(shake, park);

        zoneControl.updateRobotZone();
        robotBase.turretSubsystem.setPositionDeg(robotBase.turretSubsystem.getTurretAngle(follower, zoneControl.getCellPose()));
        robotBase.hoodSubsystem.autoSetPosition(follower.pose().distance(zoneControl.getCellPose()));
        turretCommand = new TurretDynamicVelocityCommand(zoneControl, robotBase, follower);

        commandGroup = new SequentialCommandGroup(

                //new WaitCommand(2000),
                /*new TransferCommand(robotBase),*/
                //new WaitCommand(16000),
                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(-1)),
                new FollowPathCommand(follower, toLaunch),
                new WaitCommand(1000),
                new TransferCommand(robotBase),
                new InstantCommand(() -> robotBase.deployableRampSubsystem.deploy()),
                new WaitCommand(1000),
                new FollowPathCommand(follower, toFlower),
                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(-1)),
                new WaitCommand(1000),
                new FollowPathCommand(follower, toShake),
                new WaitCommand(1000),
                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(0)),
                new TransferCommand(robotBase),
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


