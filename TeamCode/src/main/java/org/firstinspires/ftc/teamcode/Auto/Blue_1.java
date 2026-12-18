package org.firstinspires.ftc.teamcode.Auto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.Drive;
import org.firstinspires.ftc.teamcode.HiveAprilTagDetector;
import org.firstinspires.ftc.teamcode.Intake;
import org.firstinspires.ftc.teamcode.Shooter;

@Autonomous(name = "Blue 1", group = "Autonomous")
public class Blue_1 extends LinearOpMode {

    private Follower follower;
    private HiveAprilTagDetector hiveDetector;
    private Shooter shooter;
    private Intake intake;
    private final ElapsedTime shootTimer = new ElapsedTime();

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(86.5196, 132.298, 90);
    private final Pose shoot = poseFactory.of(85.2248, 106.6575, 90);
    private final Pose flowerStart = poseFactory.of(85.2248, 106.6575, 90);
    private final Pose flower = poseFactory.of(126.402, 94.842, 0);
    private final Pose flowerControl1 = poseFactory.of(101.0638, 124.6718, 0);
    private final Pose flowerControl2 = poseFactory.of(112.6372, 89.2613, 0);
    private final Pose point3Start = poseFactory.of(126.402, 94.842, 0);
    private final Pose point3 = poseFactory.of(85.1336, 106.6297, 90);
    private final Pose point3Control1 = poseFactory.of(112.5455, 88.7721, 0);
    private final Pose point3Control2 = poseFactory.of(100.2825, 124.0322, 0);
    private final Pose point4 = poseFactory.of(131.0053, 47.4485, 90);
    private final Pose point4Control1 = poseFactory.of(117.1296, 120.049, 0);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, shoot()),
                follow(follower, flower()),
                follow(follower, path3()),
                follow(follower, path4())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        org.firstinspires.ftc.teamcode.Data.HardwareMap.Init(hardwareMap);
        hiveDetector = new HiveAprilTagDetector(hardwareMap);
        shooter = new Shooter(
                org.firstinspires.ftc.teamcode.Data.HardwareMap.shooterMotor,
                org.firstinspires.ftc.teamcode.Data.HardwareMap.fireServo
        );
        intake = new Intake(
                org.firstinspires.ftc.teamcode.Data.HardwareMap.intakeMotor,
                org.firstinspires.ftc.teamcode.Data.HardwareMap.flouwerScouper,
                org.firstinspires.ftc.teamcode.Data.HardwareMap.ballDetector
        );
        shootTimer.reset();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Drive.captureAutonomousEndHeading(follower.pose().heading());
            Scheduler.execute();

            double shootDt = shootTimer.seconds();
            shootTimer.reset();
            hiveDetector.update();
            boolean shouldShoot = hiveDetector.isHiveReady() && intake.atleastOneBallOwned();
            if (shouldShoot) {
                shooter.spinUp();
                if (shooter.isReady()) {
                    shooter.fire();
                } else {
                    shooter.stopFire();
                }
            } else {
                shooter.stopFire();
                shooter.pause();
            }
            shooter.Update(shootDt);

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path shoot() {
        return Paths.line(start, shoot).constant(shoot);
    }

    public Path flower() {
        return Paths.curve(flowerStart, flowerControl1, flowerControl2, flower).linear(flowerStart, flower);
    }

    public Path path3() {
        return Paths.curve(point3Start, point3Control1, point3Control2, point3).linear(point3Start, point3);
    }

    public Path path4() {
        return Paths.curve(point3, point4Control1, point4).constant(point4);
    }
}
