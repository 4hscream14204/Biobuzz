package org.firstinspires.ftc.teamcode.opmode.auto;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.base.RobotBase;
import org.firstinspires.ftc.teamcode.commands.TransferCommand;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.DeployableRamp;
import org.firstinspires.ftc.teamcode.subsystems.TransferBlocker;
import org.screamrobotics.SuperSCREAMLib.command.CommandScheduler;
import org.screamrobotics.SuperSCREAMLib.command.FollowPathCommand;
import org.screamrobotics.SuperSCREAMLib.command.InstantCommand;
import org.screamrobotics.SuperSCREAMLib.command.SequentialCommandGroup;
import org.screamrobotics.SuperSCREAMLib.command.WaitCommand;

@Autonomous (name = "launch and leave")
public class SimpleLaunchLeaveAuto extends OpMode {
    PoseFactory posefactory  = PoseFactory.degrees();
    Pose start = posefactory.of(5, 85, 0);
    Pose midpoint = posefactory.of(30,35,0);
    Pose park = posefactory.of(11, 93, 0);
    Follower follower;
    RobotBase robotBase;
    Path path;
    Path path2;
    SequentialCommandGroup commandGroup;


    @Override
    public void init() {
        CommandScheduler.getInstance().reset();
        robotBase = new RobotBase(hardwareMap);
        follower = Constants.create(hardwareMap);
        robotBase.transferBlockerSubsystem.setPosition(TransferBlocker.TransferBlockerPosition.STOP);
        robotBase.deployableRampSubsystem.setPosition(DeployableRamp.DeployableRampPosition.AWAY);
        follower.setPose(start);
        path = line(start, midpoint).constant(start);
          path2 = line(midpoint, park).constant(midpoint);

        commandGroup = new SequentialCommandGroup(
                new WaitCommand(3000),
                new TransferCommand(robotBase),
                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(-1)),
                new FollowPathCommand(follower, path),
                new FollowPathCommand(follower, path2)
        );
    }

    @Override
    public void start() {
        CommandScheduler.getInstance().schedule(
                commandGroup
        );
    }

    @Override
    public void loop() {
        follower.update();
        CommandScheduler.getInstance().run();
        telemetry.addData("X: ", follower.pose().x());
        telemetry.addData("Y: ", follower.pose().y());
    }

    @Override
    public void stop() {

    }
}


