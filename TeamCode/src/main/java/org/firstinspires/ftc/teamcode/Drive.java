package org.firstinspires.ftc.teamcode;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Drive
{
    private DcMotor leftfront;
    private DcMotor rightfront;
    private DcMotor rightback;
    private DcMotor leftback;
    private HardwareMap hardwareMap;


    public Drive(DcMotor leftfront, DcMotor rightfront,
                 DcMotor rightback, DcMotor leftback, HardwareMap hardwareMap)
    {
        this.leftfront = leftfront;
        this.leftback = leftback;
        this.rightfront = rightfront;
        this.rightback = rightback;
        this.hardwareMap = hardwareMap;
    }

//    public void Update(double Y1, double X1, double X2)
//    {
//        double leftFrontPower =     Y1 - X1 - X2;
//        double leftBackPower =      Y1 + X1 - X2;
//        double rightFrontPower =   -Y1 - X1 - X2;
//        double rightBackPower =    -Y1 + X1 - X2;
//
//        // Normalize motor powers
//        double maxPower = Math.max(1.0, Math.max(
//                Math.max(Math.abs(leftFrontPower), Math.abs(leftBackPower)),
//                Math.max(Math.abs(rightFrontPower), Math.abs(rightBackPower))
//        ));
//
//        leftfront.setPower(leftFrontPower / maxPower);
//        leftback.setPower(leftBackPower / maxPower);
//        rightfront.setPower(rightFrontPower / maxPower);
//        rightback.setPower(rightBackPower / maxPower);
//    }

    private Follower follower;
    public void Init()
    {
        follower = Constants.create(hardwareMap);
        follower.setPose(new Pose(0, 0 ,0));
        follower.update();
    }

    public void Update(double Y1, double X1, double X2)
    {
        DrivePowers powers = ManualDrive.fieldCentric(
                Y1,
                X1,
                X2,
                follower.pose().heading()
        );
        follower.manual(powers);
        follower.update();
    }

}