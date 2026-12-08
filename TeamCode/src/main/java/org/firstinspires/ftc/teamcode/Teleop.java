package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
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
                hardwareMap.get(DcMotorEx.class, "shooter2"),
                operator
        );

        intake = new Intake(
                hardwareMap.get(DcMotorEx.class, "intake"),
                hardwareMap.get(Servo.class, "right_blocker"),
                hardwareMap.get(Servo.class, "left_blocker"),
                operator
        );

        turret = new Turret(
                hardwareMap.get(DcMotorEx.class, "turret"),
                hardwareMap.get(Servo.class, "right_hood"),
                hardwareMap.get(Servo.class, "left_hood"),
                operator
        );

        targetHandler = new TargetHandler(
                hardwareMap.get(WebcamName.class, "Webcam 1"),
                hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint")
        );

        waitForStart();


        if (opModeIsActive()) {
            while (opModeIsActive()) {
                targetHandler.getTargetCluster();
                driveTrain.MechanumDriverCentric();
                shooter.PFFBasic();
                intake.Simple();
                /*if (targetHandler.targetCluster != null) {
                    turret.PDWebcamTracking(targetHandler.targetCluster.ftcPose);
                } else {
                    turret.idleBehavior();
                }*/
                turret.Simple();
                Telemetry();
            }
        }
    }


    private void Telemetry() {

        telemetry.addData("Heading", driveTrain.pinpoint.getHeading(AngleUnit.DEGREES) - driveTrain.angleOffset);
        telemetry.addData("FrontLeft", driveTrain.Front_left.getPower());
        telemetry.addData("FrontRight", driveTrain.Front_right.getPower());
        telemetry.addData("BackLeft", driveTrain.Back_left.getPower());
        telemetry.addData("BackRight", driveTrain.Back_right.getPower());

        telemetry.addData("Turret Position", turret.turret.getCurrentPosition());
        telemetry.addData("Turret P", turret.P);
        telemetry.addData("Turret D", turret.D);

        telemetry.addData("Shooter RPM", shooter.shooter1.getVelocity());
        //telemetry.addData("Shooter P", shooter.P);
        //telemetry.addData("Shooter FF", shooter.FF);


        if (targetHandler.targetCluster != null) {

            telemetry.addData("Cluster Range", targetHandler.targetCluster.ftcPose.range);

            telemetry.addData("Cluster Bearing", targetHandler.targetCluster.ftcPose.bearing);

            telemetry.addData("Cluster Yaw", targetHandler.targetCluster.ftcPose.yaw);

        }

        telemetry.update();

    }

}