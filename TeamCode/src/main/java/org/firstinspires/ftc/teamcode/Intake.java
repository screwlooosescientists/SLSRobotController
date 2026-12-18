package org.firstinspires.ftc.teamcode;

import android.graphics.Color;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.Servo;

public class Intake
{
    private final DcMotor intakeMotor;
    private final NormalizedColorSensor ballDetector;
    private final  Servo flowerScouper;
    public boolean FlowerState;

    private enum IntakeState
    {
        IDLE,
        RUNNING,
        Ejecting
    }

    public Intake(DcMotor intakeMotor, Servo intaker, NormalizedColorSensor ballDetector)
    {
        this.intakeMotor = intakeMotor;
        intakeMotor.setPower(0);
        this.flowerScouper = intaker;
        this.ballDetector = ballDetector;
    }

    public void EnableFlowerScooper()
    {
        //TODO tune servo pos
        flowerScouper.setPosition(1);
        FlowerState = true;
    }

    public void DisableFlowerScooper()
    {
        //TODO tune servo pos
        flowerScouper.setPosition(0);
        FlowerState = false;
    }

    private IntakeState currentState = IntakeState.IDLE;

    private double maxSpeed = -1.0;


    public boolean atleastOneBallOwned()
    {
        NormalizedRGBA colors = ballDetector.getNormalizedColors();

        // Convert RGB to HSV
        float[] hsv = new float[3];
        Color.colorToHSV(colors.toColor(), hsv);

        float hue = hsv[0];
        float saturation = hsv[1];
        float value = hsv[2];

        // Check whether the detected color is yellow
        return hue >= 60 && hue <= 120 &&
                saturation >= 0.35f &&
                value >= 0;
    }

    public float[] getDetectorHSV()
    {
        NormalizedRGBA colors = ballDetector.getNormalizedColors();

        // Convert RGB to HSV
        float[] hsv = new float[3];
        Color.colorToHSV(colors.toColor(), hsv);

        float hue = hsv[0];
        float saturation = hsv[1];
        float value = hsv[2];

        return new float[]{hue, saturation, value};
    }

    // Commands
    public void start()
    {
        currentState = IntakeState.RUNNING;
    }

    public void stop()
    {
        currentState = IntakeState.IDLE;
    }

    public void eject()
    {
        currentState = IntakeState.Ejecting;
    }

    public void setMaxSpeed(double speed)
    {
        maxSpeed = Math.max(0.0, Math.min(1.0, speed));
    }

    // State machine
    public void Update()
    {
        switch (currentState)
        {
            case IDLE:
                intakeMotor.setPower(0);
                break;

            case RUNNING:
                intakeMotor.setPower(-maxSpeed);
                break;

            case Ejecting:
                intakeMotor.setPower(maxSpeed);
                break;
        }
    }
}