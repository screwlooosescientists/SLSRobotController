package org.firstinspires.ftc.teamcode;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Data.OpmodeStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Drive
{
    private final HardwareMap hardwareMap;

    public Drive(HardwareMap hardwareMap)
    {
        this.hardwareMap = hardwareMap;
    }

    private Follower follower;
    public void Init()
    {
        follower = Constants.create(hardwareMap);
        Pose endPose = OpmodeStorage.autonomousEndPose;
        follower.setPose(new Pose(endPose.x(), endPose.y(), endPose.heading() + 180));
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
        ManualDrive.driveOrHold(follower, powers);
        follower.update();
    }

}