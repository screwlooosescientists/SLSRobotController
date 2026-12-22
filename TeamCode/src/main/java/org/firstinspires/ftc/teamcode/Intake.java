package org.firstinspires.ftc.teamcode;

import android.graphics.Color;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

public class Intake
{
    private final DcMotor intakeMotor;
    private final NormalizedColorSensor ballDetector;
    private final  Servo flowerScouper;
    public boolean FlowerState;
    private boolean ballOwned = false;

    // False-state debounce
    private final ElapsedTime noBallTimer = new ElapsedTime();
    private boolean noBallTimerRunning = false;

    //TODO tune this to work reliably
    private static final double NO_BALL_DEBOUNCE_SECONDS = 1.5;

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
        flowerScouper.setPosition(-0.3);
        FlowerState = false;
    }

    private IntakeState currentState = IntakeState.IDLE;

    private double maxSpeed = -1.0;


    public boolean atleastOneBallOwned() {
        return ballOwned;
    }

    private boolean detectBall() {
        NormalizedRGBA colors = ballDetector.getNormalizedColors();

        float[] hsv = new float[3];
        Color.colorToHSV(colors.toColor(), hsv);

        float hue = hsv[0];
        float saturation = hsv[1];
        float value = hsv[2];

        return hue >= 10 && hue <= 140 &&
                saturation >= 0f &&
                value >= 0f;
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

        boolean detected = detectBall();

        if (detected) {

            // Ball detected: immediately confirm ownership
            ballOwned = true;

            // Cancel any ongoing false-state debounce
            noBallTimerRunning = false;

        } else if (ballOwned) {

            // No ball detected: start debounce timer
            if (!noBallTimerRunning) {
                noBallTimer.reset();
                noBallTimerRunning = true;
            }

            // Only report empty after continuous false detection
            if (noBallTimer.seconds() >= NO_BALL_DEBOUNCE_SECONDS) {
                ballOwned = false;
                noBallTimerRunning = false;
            }
        }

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