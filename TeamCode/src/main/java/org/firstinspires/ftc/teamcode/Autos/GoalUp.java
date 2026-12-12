package org.firstinspires.ftc.teamcode.Autos;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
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

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.Intake;
import org.firstinspires.ftc.teamcode.Shooter;
import org.firstinspires.ftc.teamcode.TargetHandler;
import org.firstinspires.ftc.teamcode.Turret;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous
public class GoalUp extends OpMode {
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private Intake intake;
    private Shooter shooter;
    private Turret turret;
    private TargetHandler targetHandler;

    // Poses
    private final Pose start = poseFactory.of(87, 133, 270);
    private final Pose pickupControl1 = poseFactory.of(87.031, 101.3699, 0);
    private final Pose pickupControl2 = poseFactory.of(133.1688, 102, 0);
    private final Pose cornerPickup = poseFactory.of(135.1967, 120.713, 94.0498);
    private final Pose scoreControl1 = poseFactory.of(135.4999, 92.9207, 0);
    private final Pose scoreControl2 = poseFactory.of(39.1732, 141.5, 0);
    private final Pose scoreControl3 = poseFactory.of(83.527, 49.1861, 0);
    private final Pose score = poseFactory.of(83, 2, 90);
    private final Pose park = poseFactory.of(130, 17, 90);

    // Actions

    private Command setTargets() {
        return null;//instant(() -> targetHandler.target1)
    }
    private Command runShooter() {
        return Command.build().setExecute(() -> shooter.PFFBasic(false));
    }

    private Command lockTurret() {
        return Command.build().setExecute(() -> turret.turret.setTargetPosition(0));
    }

    private Command lockGate(){
        return instant(() -> intake.gate.setPosition(0));
    }
    private Command score() {
        return instant(() -> intake.openBlock()).then(waitMs(2000)).then(instant(() -> intake.intake.setPower(0.85))).then(waitMs(2000)).then(instant(() -> intake.intake.setPower(0))).then(instant(() -> intake.closeBlock()));
    }
    private Command pickupCorner() {
        return parallel(
                follow(follower, Paths.curve(start, pickupControl1, pickupControl2, cornerPickup).tangent()),
                waitMs(500).then(instant(() -> intake.intake.setPower(1))).then(waitMs(3000)).then(instant(() -> intake.intake.setPower(0)))
        );
    }

    private Command moveToScore() {
        return follow(follower, Paths.curve(cornerPickup, scoreControl1, scoreControl2, scoreControl3, score).reverseTangent()).then(waitMs(4000));
    }

    private Command park(){
        return follow(follower, line(score, park).constant(90));
    }

    private Command autoRoutine() {
        return parallel(
                sequential(
                        score(),
                        pickupCorner(),
                        moveToScore(),
                        score(),
                        park()
                ),
                runShooter(),
                lockTurret(),
                lockGate()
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

        targetHandler = new TargetHandler(
                hardwareMap.get(WebcamName.class, "Webcam 1"),
                hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint")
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