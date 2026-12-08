package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("Front_left");
        c.frontRightName.set("Front_right");
        c.backLeftName.set("Back_left");
        c.backRightName.set("Back_right");
        c.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(-5.191691240926428);
        c.yPodOffset.set(-1.1021342239980623);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.2073743604217301);
                Controller secondaryTranslationalForward = Controller.proportional(0.07661928503086608);
                Controller primaryTranslationalLateral = Controller.proportional(9.243275496245303);
                Controller secondaryTranslationalLateral = Controller.proportional(3.4151433109925944);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.017272461614165235));
                c.brake.set(Controller.proportionalFeedforward(0.014681592372040449));

                c.headingFeedback.set(Controller.proportional(3.9879824367764125));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.03826214947963413, 0.0055410370899498));

                c.linearBrakeCoefficients.set(Matrix.diag(0.03976324900129217, 0.0626402232292099));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0020958194446011225, 0.001315941398248937));

                c.maxAchievableForwardVelocity.set(62.0998515815352);
                c.maxAchievableStrafeVelocity.set(40.599466462172856);
                c.naturalForwardDeceleration.set(54.764589276144534);
                c.naturalStrafeDeceleration.set(82.74436578892096);
            }
    );



}