package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Data.HardwareMap;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Teleop", group = "BioBuzz")
public class MainTeleop extends LinearOpMode {
    private Follower follower;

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
            telemetry.addData("Ball is in possesion: ", robot.intake.atleastOneBallOwned());

            //tune hsv
            telemetry.addData("HSV Value", "Hue: " + robot.intake.getDetectorHSV()[0] +
                    " Saturation: " + robot.intake.getDetectorHSV()[1] +
                    " Value: " + robot.intake.getDetectorHSV()[2]);


            telemetry.addData("Flower state: ", robot.intake.FlowerState);
            telemetry.update();
        }
    }
}