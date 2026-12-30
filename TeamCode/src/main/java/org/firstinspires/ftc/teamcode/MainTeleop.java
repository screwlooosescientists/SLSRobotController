package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Teleop", group = "BioBuzz")
public class MainTeleop extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {

        Robot robot = new Robot(gamepad1, gamepad2);
        robot.Initialize(hardwareMap);
        telemetry.addData("Status", "Initialized");
        telemetry.update();
        waitForStart();

        // Main robot loop
        while (opModeIsActive()) {
            robot.Update();

            //shooter telemetry
            telemetry.addData("Target RPM", robot.shooter.getTargetRPM());
            telemetry.addData("Measured RPM", robot.shooter.getCurrentRPM());
            telemetry.addData("Shooter state", robot.shooter.getState());
            telemetry.addData("Ball is in possession: ", robot.intake.atleastOneBallOwned());
            telemetry.addData("Voltage compensatation: ", robot.shooter.getVoltageCompensation());

            telemetry.update();
        }
    }
}