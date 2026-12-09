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
                Controller primaryTranslationalForward = Controller.proportional(0.18488064727751993);
                Controller secondaryTranslationalForward = Controller.proportional(0.06830845906716519);
                Controller primaryTranslationalLateral = Controller.proportional(0.24007035883023128);
                Controller secondaryTranslationalLateral = Controller.proportional(0.08869958278963949);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.017132244722477465));
                c.brake.set(Controller.proportionalFeedforward(0.014562408014105844));

                c.headingFeedback.set(Controller.proportional(2.960137851210173));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.03981667926224207, 0.005364336690426626));

                c.linearBrakeCoefficients.set(Matrix.diag(0.07458754278169043, 0.05350936114253602));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0010656756321176255, 0.0016727077918579367));

                c.maxAchievableForwardVelocity.set(61.38448130055169);
                c.maxAchievableStrafeVelocity.set(52.824697788179876);
                c.naturalForwardDeceleration.set(56.038527462879635);
                c.naturalStrafeDeceleration.set(83.72268993707124);
            }
    );



}