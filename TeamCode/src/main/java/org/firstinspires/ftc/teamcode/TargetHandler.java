package org.firstinspires.ftc.teamcode;

import static java.lang.Math.atan;

import com.pedropathing.revhub.localizers.PinpointConfig;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

public class TargetHandler {

    private VisionPortal visionPortal;
    public AprilTagProcessor aprilTag;
    private WebcamName webcam;
    public GoBildaPinpointDriver pinpoint;
    public PinpointConfig pinpointConfig;
    public AprilTagClusterDetection targetCluster;
    public double relHeading;
    public double turPosition;
    public Pose2D relativePosition;
    public enum Color {RED, BLUE};
    public Color teamColor = Color.BLUE;
    public Pose2D target1 = new Pose2D(DistanceUnit.INCH, 86, 182, AngleUnit.DEGREES, 0); //84
    public Pose2D target2 = new Pose2D(DistanceUnit.INCH, 86, 212, AngleUnit.DEGREES, 0); //54
    public Pose2D chosenTarget = target1;

    public TargetHandler(WebcamName webcam, GoBildaPinpointDriver pinpoint) {

        this.webcam = webcam;
        this.pinpoint = pinpoint;

        aprilTag = new AprilTagProcessor.Builder()
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                .build();
        //aprilTag.setDecimation(2);

        visionPortal = new VisionPortal.Builder()
                .setCamera(this.webcam)
                //.setCameraResolution(new Size(320, 240))
                .addProcessor(aprilTag)
                .build();

        this.pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        this.pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.REVERSED, GoBildaPinpointDriver.EncoderDirection.FORWARD);
        this.pinpoint.setOffsets(3.568810290238989, 5.359650258942852, DistanceUnit.INCH);
        this.pinpoint.resetPosAndIMU();


        /*ExposureControl exposureControl = visionPortal.getCameraControl(ExposureControl.class);
        exposureControl.setMode(ExposureControl.Mode.Manual);
        exposureControl.setExposure(8, TimeUnit.MILLISECONDS);*/

    }

    public void setStartingPosition() {
        this.pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 87, 133, AngleUnit.DEGREES,270));
    }

    public void setChosenTarget() {
        if (pinpoint.getPosY(DistanceUnit.INCH) >= 196 ) { //70
            this.chosenTarget = this.target1;
        } else {
            this.chosenTarget = this.target2;
        }
    }

    public void getTargetCluster() {
        AprilTagClusterDetection cluster;
        String checkCharacter;
        this.targetCluster = null;
        if (this.teamColor == Color.RED) {
            checkCharacter = "R";
        } else {
            checkCharacter = "B";
        }

        for (AprilTagDetection detection : aprilTag.getDetections()) {

            if (detection != null && detection.ftcPose != null) {
                cluster = (AprilTagClusterDetection) detection;
                if (Math.abs(cluster.ftcPose.roll) > 90 && cluster.metadata.name.contains(checkCharacter)) {
                    this.targetCluster = cluster;
                    //this.setRelativePosition();
                    break;
                }
            }
        }

    }

    /*public void setRelativePosition() {
        double globalAngle = this.targetCluster.ftcPose.bearing + this.relHeading + 360 * (this.turPosition/1480);

        this.relativePosition = new Pose2D(
                DistanceUnit.INCH,
                -this.targetCluster.ftcPose.range * Math.cos(Math.toRadians(globalAngle)),
                -this.targetCluster.ftcPose.range * Math.sin(Math.toRadians(globalAngle)),
                AngleUnit.DEGREES,
                this.relHeading);
        this.pinpoint.setPosition(this.relativePosition);
    }*/

}
