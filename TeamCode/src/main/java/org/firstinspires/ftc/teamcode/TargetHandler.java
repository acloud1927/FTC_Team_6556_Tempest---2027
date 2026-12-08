package org.firstinspires.ftc.teamcode;

import static java.lang.Math.atan;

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
    private AprilTagProcessor aprilTag;
    private WebcamName webcam;
    public GoBildaPinpointDriver pinpoint;
    public AprilTagClusterDetection targetCluster;
    public Pose2D relativePosition;
    public enum Color {RED, BLUE};
    public Color teamColor = Color.BLUE;

    public TargetHandler(WebcamName webcam, GoBildaPinpointDriver pinpoint) {

        this.webcam = webcam;
        this.pinpoint = pinpoint;

        aprilTag = new AprilTagProcessor.Builder().build();
        //aprilTag.setDecimation(2);

        visionPortal = new VisionPortal.Builder()
                .setCamera(this.webcam)
                //.setCameraResolution(new Size(320, 240))
                .addProcessor(aprilTag)
                .build();

        this.pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        this.pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);

        /*ExposureControl exposureControl = visionPortal.getCameraControl(ExposureControl.class);
        exposureControl.setMode(ExposureControl.Mode.Manual);
        exposureControl.setExposure(8, TimeUnit.MILLISECONDS);*/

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
                    this.relativePosition = new Pose2D(DistanceUnit.CM, 0, cluster.ftcPose.range, AngleUnit.DEGREES, 0);
                    this.pinpoint.setPosition(this.relativePosition);
                    break;
                }
            }
        }

    }

    public void updateRelativePosition() {
        pinpoint.update();
        double desiredAngle = atan(pinpoint.getPosY(DistanceUnit.CM)/pinpoint.getPosX(DistanceUnit.CM));
    }

}
