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
    public double P = 0.0065;
    public double FF = 0.0004;
    public double RPM = 1068;
    public enum tuningVars {P, FF, RPM};
    public tuningVars tuningVar = tuningVars.P;


    public Shooter(DcMotorEx shooter1, Gamepad gamepad) {
        this.shooter1 = shooter1;

        this.gamepad = gamepad;

        this.shooter1.setDirection(DcMotorEx.Direction.FORWARD);
    }

    public void Simple() {
        if (gamepad.left_trigger > 0) {
            //this.shooter1.setPower(0.6);
            //this.shooter2.setPower(0.6);
            this.shooter1.setVelocity(1095);
        } else if (gamepad.left_bumper) {
            //this.shooter1.setPower(-0.4);
            //this.shooter2.setPower(-0.4);
            this.shooter1.setPower(-0.2);
        } else {
            this.shooter1.setPower(0);
        }

    }

    public void PFFBasic(boolean enableTuning) {
        long now = System.nanoTime();
        double dTime = (this.lastTime == 0) ? 0.0 : (now - this.lastTime) / 1_000_000_000.0;
        this.lastTime = now;

        List<Double> output = Control.Loop(
                List.of(Control.LoopFactors.P, Control.LoopFactors.FF),
                List.of(P, FF),
                this.RPM,
                this.shooter1.getVelocity(),
                dTime,
                this.lastError);

        this.shooter1.setPower(output.get(0));
        this.lastError = output.get(1);

        if (enableTuning) {

            if (tuningVar == tuningVars.P) {
                if (gamepad.dpad_left) {
                    this.P += 0.0001;
                } else if (gamepad.dpad_right) {
                    this.P -= 0.0001;
                }
                if (gamepad.bWasPressed()) {
                    tuningVar = tuningVars.FF;
                }
            } else if (tuningVar == tuningVars.FF){
                if (gamepad.dpad_left) {
                    this.FF += 0.000001;
                } else if (gamepad.dpad_right) {
                    this.FF -= 0.000001;
                }
                if (gamepad.bWasPressed()) {
                    tuningVar = tuningVars.RPM;
                }
            } else if (tuningVar == tuningVars.RPM){
                if (gamepad.dpad_left) {
                    this.RPM += 0.01;
                } else if (gamepad.dpad_right) {
                    this.RPM -= 0.01;
                }
                if (gamepad.bWasPressed()) {
                    tuningVar = tuningVars.P;
                }
            }


        }

    }
    public void idleBehavior() {
        this.shooter1.setPower(0);
    }

}
