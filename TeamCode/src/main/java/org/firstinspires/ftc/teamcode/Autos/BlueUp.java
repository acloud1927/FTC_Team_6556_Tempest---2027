package org.firstinspires.ftc.teamcode.Autos;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous
public class BlueUp extends OpMode {
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();

    // Poses
    private final Pose start = poseFactory.of(87, 133, 270);
    private final Pose pickupControl1 = poseFactory.of(87.031, 101.3699, 0);
    private final Pose pickupControl2 = poseFactory.of(135.5708, 98.7667, 0);
    private final Pose cornerPickup = poseFactory.of(134, 132, 90);
    private final Pose scoreControl1 = poseFactory.of(135.4999, 92.9207, 0);
    private final Pose scoreControl2 = poseFactory.of(39.1732, 141.5, 0);
    private final Pose scoreControl3 = poseFactory.of(83.527, 49.1861, 0);
    private final Pose score = poseFactory.of(83, 10, 90);
    private final Pose park = poseFactory.of(130, 29, 90);

    // Path methods
    private Command pickupCorner() {
        return parallel(
                follow(follower, Paths.curve(start, pickupControl1, pickupControl2, cornerPickup).tangent())
                //Command.build()
                  //      .setExecute()
        );
    }

    private Path moveToScore() {
        return Paths.curve(cornerPickup, scoreControl1, scoreControl2, scoreControl3, score).reverseTangent();
    }

    private Path park(){
        return line(score, park).constant(90);
    }

    private Command autoRoutine() {
        return sequential(
                pickupCorner(),
                // Add mechanism commands here.
                follow(follower, park())
        );
    }

    @Override
    public void init() {
        Scheduler.reset();

        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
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