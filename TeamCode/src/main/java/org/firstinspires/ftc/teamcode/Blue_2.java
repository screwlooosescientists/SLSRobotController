//package org.firstinspires.ftc.teamcode;
//
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorSimple;
//import com.qualcomm.robotcore.hardware.Servo;
//import com.qualcomm.robotcore.util.Range;
//import org.firstinspires.ftc.robotcore.external.hardware.camera.BuiltinCameraDirection;
//import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
//import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.ExposureControl;
//import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.GainControl;
//import org.firstinspires.ftc.teamcode.SLS_Classes.DcMotorSLS;
//import org.firstinspires.ftc.vision.VisionPortal;
//import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
//import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
//
//import java.util.List;
//import java.util.concurrent.TimeUnit;
//
//import static org.firstinspires.ftc.teamcode.AutonomousDrive.*;
//import static org.firstinspires.ftc.teamcode.Data.AutonomousConfiguration.*;
//
//@Autonomous(name="Blue2", preselectTeleOp = "teleop")
//public class Blue_2 extends LinearOpMode {
//
//    Robot robot = new Robot(true);
//
//    @Override
//    public void runOpMode() {
//
//        robot.Initialize(hardwareMap);
//
//        telemetry.addData("Status", "Initialized");
//        telemetry.update();
//        waitForStart();
//
//        //start the shooter
//        robot.shooter.spinUp();
//
//        // Main robot loop
//        while (opModeIsActive() && !isStopRequested()) {
//            robot.Update();
//
//            if(robot.shooter.getState() == "READY")
//            {
//                robot.shooter.fire();
//            }
//            else
//            {
//                robot.shooter.stopFire();
//            }
//
//            telemetry.addData("Shooter state: ", robot.shooter.getState());
//        }
//    }
//}
//
//
//
//
//
