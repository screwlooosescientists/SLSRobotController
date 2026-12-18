package org.firstinspires.ftc.teamcode;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Drive
{
    private final HardwareMap hardwareMap;
    private static Double autonomousEndHeading;

    public Drive(HardwareMap hardwareMap)
    {
        this.hardwareMap = hardwareMap;
    }

    private Follower follower;
    public void Init()
    {
        follower = Constants.create(hardwareMap);
        follower.setPose(new Pose(0, 0, autonomousEndHeading == null ? 0.0 : autonomousEndHeading));
        follower.update();
    }

    public static void captureAutonomousEndHeading(double heading) {
        autonomousEndHeading = heading;
    }

    public static Double getAutonomousEndHeading() {
        return autonomousEndHeading;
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