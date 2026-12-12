package org.firstinspires.ftc.teamcode.Autos;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import org.firstinspires.ftc.teamcode.Intake;
import org.firstinspires.ftc.teamcode.Shooter;
import org.firstinspires.ftc.teamcode.Turret;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous
public class GoalDown extends OpMode {
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private Intake intake;
    private Shooter shooter;
    private Turret turret;

    // Poses
    private final Pose start = poseFactory.of(59, 133, 270);
    private final Pose pickup = poseFactory.of(43, 119.5, 90);
    private final Pose pickupControl1 = poseFactory.of(58.6017, 89.375, 0);
    private final Pose pickupControl2 = poseFactory.of(47.2271, 101.5007, 0);
    private final Pose pickupControl3 = poseFactory.of(46.2391, 103.4733, 0);
    private final Pose pickupSegment2Heading = poseFactory.of(46.0347, 126.8395, 90);
    private final Pose park = poseFactory.of(10, 88, 180);
    private final Pose parkControl = poseFactory.of(62.9199, 98.9162, 0);


    // Actions
    private Command runShooter() {
        return Command.build().setExecute(() -> shooter.PFFBasic(false));
    }

    private Command lockTurret() {
        return Command.build().setExecute(() -> turret.turret.setTargetPosition(0));
    }

    private Command score() {
        return instant(() -> intake.openBlock()).then(waitMs(2000)).then(instant(() -> intake.intake.setPower(0.85))).then(waitMs(2000)).then(instant(() -> intake.intake.setPower(0))).then(instant(() -> intake.closeBlock()));
    }

    public Command pickupFlower() {
        return parallel(
                follow(follower, Paths.curve(start, pickupControl1, pickupControl2, pickupControl3, pickup).heading(Interpolator.piecewise().until(0.5, Interpolator.tangent).until(1, Interpolator.constant(pickupSegment2Heading)))),
                waitMs(750).then(instant(() -> intake.gate.setPosition(0.53))).then(instant(() -> intake.intake.setPower(1))).then(waitMs(5000)).then(instant(() -> intake.intake.setPower(0)))
        );
    }

    public Command returnToStart() {
        return parallel(
                follow(follower, Paths.curve(pickup, pickupControl3, pickupControl2, pickupControl1, start).reverseTangent()),
                waitMs(1000).then(instant(() -> intake.gate.setPosition(0)))
        );
    }

    public Command park() {
        return follow(follower, Paths.curve(start, parkControl, park).tangent());
    }

    private Command autoRoutine() {
        return parallel(
                sequential(
                        waitMs(7000),
                        score(),
                        pickupFlower(),
                        returnToStart(),
                        score(),
                        park()
                ),
                runShooter(),
                lockTurret()
        );
    }

    @Override
    public void init() {
        Scheduler.reset();

        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();


        intake = new Intake(
                hardwareMap.get(DcMotorEx.class, "intake"),
                hardwareMap.get(Servo.class, "right_blocker"),
                hardwareMap.get(Servo.class, "left_blocker"),
                hardwareMap.get(Servo.class, "gate"),
                gamepad1
        );

        shooter = new Shooter(
                hardwareMap.get(DcMotorEx.class, "shooter1"),
                gamepad1
        );

        turret = new Turret(
                hardwareMap.get(DcMotorEx.class, "turret"),
                gamepad1
        );

    }

    @Override
    public void start() {
        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();
        // add your other methods needed in the loop here

        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.update();
    }
}