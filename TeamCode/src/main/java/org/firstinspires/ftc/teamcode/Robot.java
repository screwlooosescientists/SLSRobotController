package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Data.HardwareMap;
import org.firstinspires.ftc.teamcode.Data.InputController;
import org.firstinspires.ftc.teamcode.Data.InputState;
import org.firstinspires.ftc.teamcode.SLS_Classes.AprilTagVisionSLS;

public class Robot {

    // Components
    InputController inputController;
    Drive drive;
    Shooter shooter;
    Intake intake;
    AprilTagVisionSLS visionSLS;

    // Gamepads
    Gamepad gamepad1;
    Gamepad gamepad2;

    // Delta time
    private final ElapsedTime updateTimer = new ElapsedTime();
    private double deltaTime;

    public Robot(Gamepad gamepad1, Gamepad gamepad2) {
        this.gamepad1 = gamepad1;
        this.gamepad2 = gamepad2;

        inputController = new InputController(gamepad1, gamepad2);
    }

    /**
     * Initializes the robot components from the hardware map.
     */
    public void Initialize(
            com.qualcomm.robotcore.hardware.HardwareMap hardwareMap) {

        HardwareMap.Init(hardwareMap);

        // Configure battery voltage compensation
        HardwareMap.shooterMotor.setVoltageCompensation(
                HardwareMap.battery::getVoltage,
                12.0
        );

        drive = new Drive(hardwareMap);
        shooter = new Shooter(HardwareMap.shooterMotor, HardwareMap.fireServo);
        intake = new Intake(HardwareMap.intakeMotor, HardwareMap.flouwerScouper, HardwareMap.ballDetector);
        visionSLS = new AprilTagVisionSLS(HardwareMap.cam);

        drive.Init();
        // Start timing after initialization
        updateTimer.reset();
    }

    /**
     * Updates the states of all components.
     */
    public void Update() {

        // Calculate delta time in seconds
        deltaTime = updateTimer.seconds();
        updateTimer.reset();

        // Read controller inputs
        InputState input = inputController.Update();

        // ---------------- DRIVE ----------------
        drive.Update(
                input.driveForward,
                input.driveStrafe,
                input.driveTurn
        );

        // ---------------- SHOOTER ----------------
        if (input.shooterOn) {
            shooter.setMaxSpeed(input.maxShooterSpeed);
            shooter.spinUp();
        }
        else if (input.shooterOff) {
            shooter.pause();
        }

        if(input.fire)
        {
            shooter.fire();
        }
        else
        {
            shooter.stopFire();
        }
        shooter.Update(deltaTime);

        // ---------------- INTAKE ----------------
        if (input.intakeOn) {
            intake.start();
        }
        else if (input.intakeOff) {
            intake.stop();
        } else if (input.ejectIntake) {
            intake.eject();
        }

        if(input.flowerScooper)
        {
            intake.EnableFlowerScooper();
        }
        else
        {
            intake.DisableFlowerScooper();
        }
        intake.Update();
    }

    public double getDeltaTime() {
        return deltaTime;
    }
}