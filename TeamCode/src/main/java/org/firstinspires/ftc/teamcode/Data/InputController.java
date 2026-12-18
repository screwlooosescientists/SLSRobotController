package org.firstinspires.ftc.teamcode.Data;

import com.qualcomm.robotcore.hardware.Gamepad;

public class InputController {

    private final Gamepad gamepad1;
    private final Gamepad gamepad2;

    // Adjustable speed limits
    private double maxShooterSpeed = 1;

    public InputController(Gamepad gamepad1, Gamepad gamepad2) {
        this.gamepad1 = gamepad1;
        this.gamepad2 = gamepad2;
    }

    public InputState Update() {

        InputState inputs = new InputState();

        // =========================
        // DRIVETRAIN INPUTS
        // =========================

        inputs.driveForward = -gamepad1.left_stick_y;
        inputs.driveStrafe = -gamepad1.left_stick_x;
        inputs.driveTurn = -gamepad1.right_stick_x;

        // =========================
        // SHOOTER INPUTS
        // =========================

        inputs.shooterOn = gamepad2.left_trigger > 0.5;
        inputs.shooterOff = !inputs.shooterOn && gamepad2.left_bumper;


        if(gamepad2.triangle)
        {
            inputs.fire = true;
        }
        else
        {
           inputs.fire = false;
        }

        if(gamepad2.circle)
        {
            inputs.flowerScooper = true;
        }
        else
        {
            inputs.flowerScooper = false;
        }

        // =========================
        // INTAKE INPUTS
        // =========================

        inputs.intakeOn = gamepad2.right_trigger > 0.5;
        inputs.intakeOff = !inputs.intakeOn && gamepad2.right_bumper;
        inputs.ejectIntake = gamepad2.dpad_down;

        // =========================
        // OUTPUT VALUES
        // =========================
        inputs.maxShooterSpeed = maxShooterSpeed;

        return inputs;
    }
}