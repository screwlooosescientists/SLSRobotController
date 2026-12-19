package org.firstinspires.ftc.teamcode.Auto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.teamcode.Data.OpmodeStorage;
import org.firstinspires.ftc.teamcode.Data.HardwareMap;
import org.firstinspires.ftc.teamcode.Intake;
import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.Shooter;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "Blue 2", group = "Autonomous")
public class Blue_2 extends LinearOpMode {

    private Follower follower;
    private  Intake intake;
    private Shooter shooter;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose blue2 = poseFactory.of(78.6807, 8.8193, -90);
    private final Pose point1 = poseFactory.of(83.8252, 31.1605, -90);
    private final Pose point2 = poseFactory.of(94.4832, 12.6133, -90);
    private final Pose point2Control1 = poseFactory.of(93.3861, 29.6584, 0);
    private final Pose point3 = poseFactory.of(83.4042, 31.5767, -90);
    private final Pose point3Control1 = poseFactory.of(93.3636, 29.8912, 0);
    private final Pose point4 = poseFactory.of(133.2477, 22.6876, -90);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                //start spinning up the shooter
                instant(() -> shooter.spinUp()),

                // Drive to the shooting position
                follow(follower, path1()),

                // Start the shooter
                instant(() -> intake.start()),
                instant(() -> shooter.startContinuousFiring()),

                // Wait until the sensor detects no more balls
                waitUntil(() -> !intake.atleastOneBallOwned()),
                instant(() -> intake.start()),

                // Stop the shooter
                instant(() -> shooter.stopContinuousFiring()),

                // Continue autonomous
                follow(follower, path2()),
                follow(follower, path3()),
                follow(follower, path4())
        );
    }

    @Override
    public void runOpMode() {

        Scheduler.reset();

        HardwareMap.Init(hardwareMap);
        follower = Constants.create(hardwareMap);
        shooter = new Shooter(HardwareMap.shooterMotor, HardwareMap.fireServo);
        intake = new Intake(HardwareMap.intakeMotor, HardwareMap.flouwerScouper, HardwareMap.ballDetector);
        // Initialize shooter and intake here using your existing setup.

        follower.setPose(blue2);
        follower.update();

        waitForStart();

        if (isStopRequested()) return;

        try {
            schedule(autoRoutine());

            double previousTime = getRuntime();

            while (opModeIsActive()) {

                double currentTime = getRuntime();
                double dt = currentTime - previousTime;
                previousTime = currentTime;

                // Update PedroPathing
                follower.update();

                // Update shooter
                shooter.Update(dt);
                intake.Update();


                // Execute Ivy commands
                Scheduler.execute();

                telemetry.addData("Shooter state", shooter.getState());
                telemetry.addData("Shooter RPM", shooter.getCurrentRPM());

                telemetry.addData("Continuous firing",
                        shooter.isContinuousFiring());

                telemetry.addData("Balls owned",
                        intake.atleastOneBallOwned());

                telemetry.addData("X", follower.pose().x());
                telemetry.addData("Y", follower.pose().y());

                telemetry.update();
            }


        } finally {
            shooter.stopContinuousFiring();
            Scheduler.reset();
            OpmodeStorage.autonomousEndPose = follower.pose();
        }
    }




    public Path path1() {
        return Paths.line(blue2, point1).linear(blue2, point1);
    }

    public Path path2() {
        return Paths.curve(point1, point2Control1, point2).constant(point2);
    }

    public Path path3() {
        return Paths.curve(point2, point3Control1, point3).constant(point3);
    }

    public Path path4() {
        return Paths.line(point3, point4).constant(point4);
    }
}
