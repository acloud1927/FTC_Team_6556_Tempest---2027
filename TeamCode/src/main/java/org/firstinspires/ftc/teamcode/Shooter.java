package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcontroller.internal.PermissionValidatorWrapper;
import org.firstinspires.ftc.vision.apriltag.AprilTagPoseFtc;

import java.util.List;

public class Shooter {

    public DcMotorEx shooter1;
    public DcMotorEx shooter2;
    public Gamepad gamepad;
    public double lastError = 0;
    public long lastTime = 0;

    public double P = 0.005;
    public double FF = 0.0004;
    public boolean Pselected = true;

    public Shooter(DcMotorEx shooter1, DcMotorEx shooter2, Gamepad gamepad) {
        this.shooter1 = shooter1;
        this.shooter2 = shooter2;

        this.gamepad = gamepad;

        this.shooter1.setDirection(DcMotorEx.Direction.FORWARD);
        this.shooter2.setDirection(DcMotorEx.Direction.REVERSE);
    }

    public void Simple() {
        if (gamepad.left_trigger > 0) {
            //this.shooter1.setPower(0.6);
            //this.shooter2.setPower(0.6);
            this.shooter1.setVelocity(1095);
            this.shooter2.setVelocity(1095);//2200
        } else if (gamepad.left_bumper) {
            //this.shooter1.setPower(-0.4);
            //this.shooter2.setPower(-0.4);
            this.shooter1.setPower(-0.2);
            this.shooter2.setPower(-0.2);
        } else {
            this.shooter1.setPower(0);
            this.shooter2.setPower(0);
        }

    }

    public void PFFBasic() {
        long now = System.nanoTime();
        double dTime = (this.lastTime == 0) ? 0.0 : (now - this.lastTime) / 1_000_000_000.0;
        this.lastTime = now;

        List<Double> output = Control.Loop(
                List.of(Control.LoopFactors.P, Control.LoopFactors.FF),
                List.of(P, FF),
                1100,
                this.shooter1.getVelocity(),
                dTime,
                this.lastError);

        this.shooter1.setPower(output.get(0));
        this.lastError = output.get(1);

        if (Pselected) {
            if (gamepad.yWasPressed()) {this.P +=0.0001;} else if (gamepad.aWasPressed()) {this.P -=0.0001;}
        } else {
            if (gamepad.yWasPressed()) {this.FF +=0.00001;} else if (gamepad.aWasPressed()) {this.FF -=0.00001;}
        }

        if (gamepad.bWasPressed()) {
            Pselected = !Pselected;
        }

    }
    public void idleBehavior() {
        this.shooter1.setPower(0);
    }

}
