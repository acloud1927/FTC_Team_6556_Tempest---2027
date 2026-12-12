package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.vision.apriltag.AprilTagPoseFtc;

import java.util.List;

public class Turret {

    public DcMotorEx turret;
    public Servo hoodRight;
    public Servo hoodLeft;
    public Gamepad gamepad;
    public double lastError = 0;
    public long lastTime = 0;
    public double P = 0.025;
    public double D = 0;
    public boolean Pselected = true;
    public int upperLimit = 555;
    public int lowerLimit = -370;

    public Turret(DcMotorEx turret, Gamepad gamepad) {
        this.turret = turret;

        this.gamepad = gamepad;

        this.turret.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        this.turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        this.turret.setTargetPosition(0);
        this.turret.setMode(DcMotorEx.RunMode.RUN_TO_POSITION);
        this.turret.setDirection(DcMotor.Direction.REVERSE);
    }

    public void Simple() {
        if (gamepad.dpad_left) {
            this.turret.setPower(0.25);
        } else if (gamepad.dpad_right) {
            this.turret.setPower(-0.25);
        } else {
            this.turret.setPower(0);
        }

       /*if (gamepad.dpad_right) {
            this.hoodRight.setPosition(1);
            this.hoodLeft.setPosition(0);
        } else if (gamepad.dpad_left) {
            this.hoodRight.setPosition(0);//about 90: 120.0 * (1.0 /180.0): 2/3
            this.hoodLeft.setPosition(1);// about 90: 60.0 * (1.0 /180.0): 1/3
        }*/
        // limelight angle + arcTan(pose Z, pose D) + a few more degrees
    }

    public void SimpleWebcamTracking (AprilTagPoseFtc targetPose) {

        this.turret.setPower(targetPose.yaw * 0.01);

    }

    public void lockTurret() {
        this.turret.setPower(0.5);
    }

    public void PDWebcamTracking (AprilTagPoseFtc targetPose, boolean enableTuning) {
        long now = System.nanoTime();
        double dTime = (this.lastTime == 0) ? 0.0 : (now - this.lastTime) / 1_000_000_000.0;
        this.lastTime = now;

        List<Double> output = Control.Loop(
                List.of(Control.LoopFactors.P, Control.LoopFactors.D),
                List.of(this.P, this.D),
                0,
                targetPose.yaw,
                dTime,
                this.lastError);

        this.turret.setPower(output.get(0));
        this.lastError = output.get(1);

        if (enableTuning) {
            if (Pselected) {
                if (gamepad.yWasPressed()) {
                    this.P += 0.01;
                } else if (gamepad.aWasPressed()) {
                    this.P -= 0.01;
                }
            } else {
                if (gamepad.yWasPressed()) {
                    this.D += 0.00001;
                } else if (gamepad.aWasPressed()) {
                    this.D -= 0.00001;
                }
            }

            if (gamepad.bWasPressed()) {
                Pselected = !Pselected;
            }
        }
    }

    public void SimpleOdometryTracking(Pose2D target, Pose2D roboPos, double heading) {
        double robotAngle = Math.atan2((target.getY(DistanceUnit.INCH) - roboPos.getY(DistanceUnit.INCH)), (target.getX(DistanceUnit.INCH) - roboPos.getX(DistanceUnit.INCH)));
        double turretAngle = Math.toDegrees(robotAngle) + (heading - 180);
        double targetPosition = -(((turretAngle + 180) % 360 + 360) % 360 - 180);
        this.turret.setTargetPosition((int) Math.min(Math.max((targetPosition / 360.0) * 1480, this.lowerLimit), this.upperLimit));
        this.turret.setPower(0.9);
    }

    public void OdometryTracking(Pose2D target, Pose2D roboPos, double heading) {

        final double ENCODER_SIGN = -1.0;

        double robotAngle = Math.toDegrees(Math.atan2(target.getX(DistanceUnit.INCH) - roboPos.getX(DistanceUnit.INCH), target.getY(DistanceUnit.INCH) - roboPos.getY(DistanceUnit.INCH)));

        // Calculate desired turret angle relative to robot
        double desiredAngle = robotAngle - heading - 180;

        // Find the closest equivalent angle within mechanical limits
        double bestTarget = turret.getCurrentPosition();
        double bestDistance = Double.MAX_VALUE;

        for (int i = -3; i <= 3; i++) {

            double candidateAngle = desiredAngle + (360.0 * i);

            int candidateTicks = (int) Math.round(
                    candidateAngle * 1480 / -360.0
            );

            if (candidateTicks >= lowerLimit && candidateTicks <= upperLimit) {

                double distance = Math.abs(candidateTicks - turret.getCurrentPosition());

                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestTarget = candidateTicks;
                }
            }
        }

        if (bestDistance != Double.MAX_VALUE) {
            turret.setTargetPosition((int) bestTarget);
        }

        turret.setPower(0.9);

    }


        public void idleBehavior() {this.turret.setPower(0);}

}
