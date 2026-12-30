package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;

@TeleOp(name = "Teleop")
public class Teleop extends LinearOpMode {

    private DriveTrain driveTrain;
    private Shooter shooter;
    private Intake intake;
    private Turret turret;
    private TargetHandler targetHandler;

    @Override
    public void runOpMode() {

        Gamepad driver = gamepad1;
        Gamepad operator = gamepad1;

        driveTrain = new DriveTrain(
                hardwareMap.get(DcMotorEx.class, "Back_right"),
                hardwareMap.get(DcMotorEx.class, "Front_right"),
                hardwareMap.get(DcMotorEx.class, "Back_left"),
                hardwareMap.get(DcMotorEx.class, "Front_left"),
                driver,
                hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint")
        );

        shooter = new Shooter(
                hardwareMap.get(DcMotorEx.class, "shooter1"),
                operator
        );

        intake = new Intake(
                hardwareMap.get(DcMotorEx.class, "intake"),
                hardwareMap.get(Servo.class, "right_blocker"),
                hardwareMap.get(Servo.class, "left_blocker"),
                hardwareMap.get(Servo.class, "gate"),
                operator
        );

        turret = new Turret(
                hardwareMap.get(DcMotorEx.class, "turret"),
                operator
        );

        targetHandler = new TargetHandler(
                hardwareMap.get(WebcamName.class, "Webcam 1"),
                hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint")
        );

        waitForStart();

        targetHandler.setStartingPosition();

        if (opModeIsActive()) {
            while (opModeIsActive()) {
                targetHandler.setChosenTarget();
                targetHandler.relHeading = driveTrain.pinpoint.getHeading(AngleUnit.DEGREES) - driveTrain.angleOffset;
                driveTrain.MechanumDriverCentric();
                shooter.PFFBasic(false);
                intake.Simple();
                if (targetHandler.chosenTarget != null) {
                    turret.SimpleOdometryTracking(targetHandler.chosenTarget, targetHandler.pinpoint.getPosition(), driveTrain.pinpoint.getHeading(AngleUnit.DEGREES));
                }
                Telemetry();
            }
        }
    }


    private void Telemetry() {

        telemetry.addData("Heading", targetHandler.relHeading);
        telemetry.addData("X", targetHandler.pinpoint.getPosX(DistanceUnit.INCH));
        telemetry.addData("Y", targetHandler.pinpoint.getPosY(DistanceUnit.INCH));

        telemetry.addData("Turret Position", turret.turret.getCurrentPosition());
        //telemetry.addData("Turret P", turret.P);
        //telemetry.addData("Turret D", turret.D);

        telemetry.addData("Selected Variable", shooter.tuningVar);
        telemetry.addData("Goal RPM", shooter.RPM);
        telemetry.addData("Actual RPM", shooter.shooter1.getVelocity());
        telemetry.addData("Shooter P", shooter.P);
        telemetry.addData("Shooter FF", shooter.FF);

        telemetry.addData("Intake Current", intake.intake.getCurrent(CurrentUnit.AMPS));


        if (targetHandler.targetCluster != null) {

            telemetry.addData("Cluster Range", targetHandler.targetCluster.ftcPose.range);

            telemetry.addData("Cluster Bearing", targetHandler.targetCluster.ftcPose.bearing);

            telemetry.addData("Cluster Yaw", targetHandler.targetCluster.ftcPose.yaw);

        }

        telemetry.update();

    }

}