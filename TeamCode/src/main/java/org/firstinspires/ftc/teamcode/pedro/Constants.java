package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.*;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("left_front");
        c.frontRightName.set("right_front");
        c.backLeftName.set("left_back");
        c.backRightName.set("right_back");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(0.35235048279048886);
        c.yPodOffset.set(-3.3235754178264947);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.19324700282824372);
                Controller secondaryTranslationalForward = Controller.proportional(0.07139960389002009);
                Controller primaryTranslationalLateral = Controller.proportional(0.24757322217369673);
                Controller secondaryTranslationalLateral = Controller.proportional(0.09147169031484914);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.021306456216896863));
                c.brake.set(Controller.proportionalFeedforward(0.018110487784362334));

                c.headingFeedback.set(Controller.proportional(2.100275515558125));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.054021916342267134, 0.006996171462658205));

                c.linearBrakeCoefficients.set(Matrix.diag(0.10525157980442788, 0.06615533896505908));
                c.quadraticBrakeCoefficients.set(Matrix.diag(8.12461969070038E-4, 0.001819613193022202));

                c.maxAchievableForwardVelocity.set(48.414898880406874);
                c.maxAchievableStrafeVelocity.set(40.11119421720497);
                c.naturalForwardDeceleration.set(66.82448735239191);
                c.naturalStrafeDeceleration.set(89.37305133212358);
            }
    );

    public static Follower create(HardwareMap h) {
       return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig));
    }
}