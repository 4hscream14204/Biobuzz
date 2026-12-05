package org.firstinspires.ftc.teamcode.opmode.teleop;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.digitalchickenlabs.OctoQuad;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.skeletonarmy.marrow.zones.PolygonZone;

import org.firstinspires.ftc.teamcode.base.CustomGamepad;
import org.firstinspires.ftc.teamcode.base.DataStorage;
import org.firstinspires.ftc.teamcode.base.RobotBase;
import org.firstinspires.ftc.teamcode.base.ZoneControl;
import org.firstinspires.ftc.teamcode.commands.ResetPoseCommand;
import org.firstinspires.ftc.teamcode.commands.TransferCommand;
import org.firstinspires.ftc.teamcode.commands.TurretDynamicVelocityCommand;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.DeployableRamp;
import org.firstinspires.ftc.teamcode.subsystems.TransferBlocker;
import org.screamrobotics.SuperSCREAMLib.command.CommandScheduler;
import org.screamrobotics.SuperSCREAMLib.command.InstantCommand;
import org.screamrobotics.SuperSCREAMLib.command.SequentialCommandGroup;
import org.screamrobotics.SuperSCREAMLib.command.button.Trigger;
import org.screamrobotics.SuperSCREAMLib.gamepad.GamepadEx;
import org.screamrobotics.SuperSCREAMLib.gamepad.GamepadKeys;

import java.util.List;

@Configurable
@TeleOp(name = "Burger Toad")
public class BurgerToadTeleOp extends OpMode {
    RobotBase robotBase;
    Follower follower;
    PoseFactory poseFactory = PoseFactory.degrees();
    Pose start;
    GamepadEx chassisController;
    GamepadEx backupController;
    double velocity = 0;
    ZoneControl zoneControl;
    public double intakePower = 0;
    PanelsTelemetry panelsTelemetry = PanelsTelemetry.INSTANCE;
    CustomGamepad mainControllerCG;
    CustomGamepad backupControllerCG;

    PolygonZone robotZone = new PolygonZone(18, 18);

    public final Pose launchPose = new Pose(58, 72);

    double loopTime;
    double previousLoop;
    ElapsedTime timer;

    List<LynxModule> allHubs;

    double rightStickX;

    @Override
    public void init() {
        OctoQuad oq = hardwareMap.get(OctoQuad.class, "octoquad");
        OctoQuad.LocalizerDataBlock oqLocalizer = new OctoQuad.LocalizerDataBlock();
        oq.readLocalizerData(oqLocalizer);
        oq.close();
        CommandScheduler.getInstance().reset();
        chassisController = new GamepadEx(gamepad1);
        backupController = new GamepadEx(gamepad2);
        robotBase = new RobotBase(hardwareMap);
        follower = Constants.create(hardwareMap);
        start = poseFactory.of(oqLocalizer.posX_mm/25.4, oqLocalizer.posY_mm/25.4, Math.toDegrees(oqLocalizer.heading_rad));
        zoneControl = new ZoneControl(robotZone, follower);
        timer = new ElapsedTime();
        //DataStorage.currentCellPose = DataStorage.redCellPoseAudience;

        allHubs = hardwareMap.getAll(LynxModule.class);

        for (LynxModule hub: allHubs){
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        new Trigger(() -> chassisController.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) > 0.1)
                .whileActiveContinuous(() -> CommandScheduler.getInstance().schedule(
                        new InstantCommand(() -> robotBase.intakeSubsystem.setPower(
                                (- chassisController.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER))))))
                .whenInactive(() -> CommandScheduler.getInstance().schedule(
                        new InstantCommand(() -> robotBase.intakeSubsystem.setPower(0))
                ));
        new Trigger(() -> chassisController.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER) > 0.1)
                .whileActiveContinuous(() -> CommandScheduler.getInstance().schedule(
                        new SequentialCommandGroup( new InstantCommand(() -> robotBase.transferBlockerSubsystem.setPosition(TransferBlocker.TransferBlockerPosition.RELEASE)),
                                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(
                                (chassisController.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER)))))))
                .whenInactive(() -> CommandScheduler.getInstance().schedule(
                        new SequentialCommandGroup( new InstantCommand(() -> robotBase.transferBlockerSubsystem.setPosition(TransferBlocker.TransferBlockerPosition.STOP)),
                                new InstantCommand(() -> robotBase.intakeSubsystem.setPower(
                                        (0)))))
                );

        mainControllerCG = new CustomGamepad(chassisController, robotBase, follower, hardwareMap);
        mainControllerCG.chassisControl();

        backupControllerCG = new CustomGamepad(backupController, robotBase, follower, hardwareMap);
        backupControllerCG.backupControl();

        /*chassisController.getGamepadButton(GamepadKeys.Button.DPAD_UP)
                .whenPressed(()->CommandScheduler.getInstance().schedule(new InstantCommand(()->velocity += 100)));

        chassisController.getGamepadButton(GamepadKeys.Button.DPAD_DOWN)
                .whenPressed(()->CommandScheduler.getInstance().schedule(new InstantCommand(()->velocity -= 100)));

        chassisController.getGamepadButton(GamepadKeys.Button.DPAD_LEFT)
                .whenPressed(()->CommandScheduler.getInstance().schedule(new InstantCommand(()->velocity -= 20)));

        chassisController.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT)
                .whenPressed(()->CommandScheduler.getInstance().schedule(new InstantCommand(()->velocity += 20)));

        chassisController.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER)
                .whenPressed(()->CommandScheduler.getInstance().schedule(new InstantCommand(()->robotBase.deployableRampSubsystem.toggleRamp())));

        chassisController.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER)
                .whenPressed(()->CommandScheduler.getInstance().schedule(new TransferCommand(robotBase)));

        chassisController.getGamepadButton(GamepadKeys.Button.START)
                .whenPressed(()->CommandScheduler.getInstance().schedule(new ResetPoseCommand(follower, hardwareMap, chassisController, robotBase.chassisSubsystem)));

        backupController.getGamepadButton(GamepadKeys.Button.A)
                .whenPressed(()->CommandScheduler.getInstance().schedule(new InstantCommand(()->robotBase.deployableRampSubsystem.undeploy())));

        backupController.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER)
                .whenPressed(()->CommandScheduler.getInstance().schedule(new InstantCommand(()->robotBase.transferBlockerSubsystem.setPosition(TransferBlocker.TransferBlockerPosition.STOP))));

        backupController.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER)
                .whenPressed(()->CommandScheduler.getInstance().schedule(new InstantCommand(()->robotBase.transferBlockerSubsystem.setPosition(TransferBlocker.TransferBlockerPosition.RELEASE))));

        new Trigger(()->robotBase.distanceSensorSubsystem.hasFourPollen())
                .whenActive(()->CommandScheduler.getInstance().schedule(new InstantCommand(()->chassisController.gamepad.rumble(1000))));*/

        follower.setPose(start);

    }

    @Override
    public void init_loop() {
        follower.update();
        zoneControl.updateRobotZone();
    }

    @Override
    public void start() {
        timer.reset();
        follower.update();
        zoneControl.updateRobotZone();
        robotBase.deployableRampSubsystem.deployableRampServo1.setPosition(DeployableRamp.DeployableRampPosition.AWAY.value);
        CommandScheduler.getInstance().schedule(new TurretDynamicVelocityCommand(zoneControl, robotBase, follower));
        robotBase.transferBlockerSubsystem.setPosition(TransferBlocker.TransferBlockerPosition.STOP);
        //robotBase.launcherSubsystem.launcherMotor.setVelocity(1800);
    }

    @Override
    public void loop() {
        for (LynxModule hub : allHubs) {
            hub.clearBulkCache();
        }
        chassisController.readButtons();
        backupController.readButtons();

        zoneControl.updateRobotZone();

        robotBase.chassisSubsystem.driveAndHold(gamepad1, follower, timer);

        /*DrivePowers powers = ManualDrive.fieldCentric(
                (-gamepad1.left_stick_y * Math.abs(gamepad1.left_stick_y)),
                (-gamepad1.left_stick_x * Math.abs(gamepad1.left_stick_x)),
                (-gamepad1.right_stick_x * Math.abs(gamepad1.right_stick_x)),
                follower.pose().heading()
        );
        ManualDrive.driveOrHold(follower, powers);*/

        loopTime = timer.milliseconds() - previousLoop;
        previousLoop = timer.milliseconds();

        //robotBase.launcherSubsystem.setVelocity(velocity);
        //robotBase.intakeSubsystem.setPower(intakePower);


        follower.update();
        CommandScheduler.getInstance().run();
      //  panelsTelemetry.getTelemetry().addData("Velocity", robotBase.launcherSubsystem.getVelocity());
  //      panelsTelemetry.getTelemetry().addData("PID Output Power", robotBase.launcherSubsystem.calculatePower(velocity));
        //panelsTelemetry.getTelemetry().addData("Left Servo Position: ", robotBase.turretSubsystem.turretServoL.getPosition());
        //panelsTelemetry.getTelemetry().addData("Right Servo Position: ", robotBase.turretSubsystem.turretServoR.getPosition());
      //  telemetry.addData("Turret Angle: ", robotBase.turretSubsystem.getTurretAngle(follower, TurretDynamicVelocityCommand.cellPoseScoring));
        //telemetry.addData("Turret Servo Position", robotBase.turretSubsystem.convertDegToServoPos(robotBase.turretSubsystem.getTurretAngle(follower, TurretDynamicVelocityCommand.cellPoseScoring)));
        telemetry.addData("X: ", follower.pose().x());
        telemetry.addData("Y: ", follower.pose().y());
       // telemetry.addData("Voltage", robotBase.expansionHubVoltageSensor.getVoltage());
        telemetry.addData("Launch Velocity", robotBase.launcherSubsystem.getVelocity());
        telemetry.addData("Power", robotBase.launcherSubsystem.launcherMotor.getPower());
        telemetry.addData("Velocity variable", velocity);
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Cell", zoneControl.getCell());
        telemetry.addData("Distance: ", follower.pose().distance(TurretDynamicVelocityCommand.launchPose));
        telemetry.addData("Loop Time", loopTime);
   //     panelsTelemetry.getTelemetry().update();
    }
}
