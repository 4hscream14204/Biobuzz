package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.OctoQuadConfig;
import com.pedropathing.revhub.localizers.OctoQuadLocalizer;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.digitalchickenlabs.OctoQuad;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static SixWheelConfig drivetrainConfig = new SixWheelConfig(c -> {
        c.frontLeftName.set("leftFront");
        c.frontRightName.set("rightFront");
        c.backLeftName.set("leftRear");
        c.backRightName.set("rightRear");
        c.backLeft2Name.set("leftMiddle");
        c.frontRight2Name.set("rightMiddle");
        c.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeft2Direction.set(DcMotorSimple.Direction.FORWARD);
        c.frontRight2Direction.set(DcMotorSimple.Direction.REVERSE);
    });

    public static OctoQuadConfig localizerConfig = new OctoQuadConfig(c -> {
        c.name.set("octoquad");
        c.xPodPort.set(1);
        c.yPodPort.set(0);
        c.ticksPerUnit.set(505.316944406);
        c.xPodOffset.set(2.5590551181102366);
        c.yPodOffset.set(-6.120866141732283);
        c.xPodDirection.set(OctoQuad.EncoderDirection.REVERSE);
        c.yPodDirection.set(OctoQuad.EncoderDirection.REVERSE);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
        c.i2cRecoveryMode.set(OctoQuad.I2cRecoveryMode.MODE_1_PERIPH_RST_ON_FRAME_ERR);
        c.headingScalar.set(1.0172751974456191);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.20792951396724793);
                Controller secondaryTranslationalForward = Controller.proportional(0.07682439943195897);
                Controller primaryTranslationalLateral = Controller.proportional(0.2873780909166761);
                Controller secondaryTranslationalLateral = Controller.proportional(0.10617852570969852);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.008187184654802334));
                c.brake.set(Controller.proportionalFeedforward(0.006959106956581983));

                c.headingFeedback.set(Controller.proportional(4.086234802934139));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06915494632002783, 0.005168688745704166));

                c.linearBrakeCoefficients.set(Matrix.diag(0.12899805546260448, 0.050860910824289736));
                c.quadraticBrakeCoefficients.set(Matrix.diag(9.865655068651787E-4, 0.0019703925514780664));

                c.maxAchievableForwardVelocity.set(107.50561913621945);
                c.maxAchievableStrafeVelocity.set(84.89885559576855);
                c.naturalForwardDeceleration.set(22.898058242822575);
                c.naturalStrafeDeceleration.set(49.76486083729203);
            }
    );

    public static Follower create(HardwareMap h) {
        return new Follower(
                new OctoQuadLocalizer(h, localizerConfig),
                new SixWheelDrivetrain(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}