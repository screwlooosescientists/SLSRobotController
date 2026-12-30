
package org.firstinspires.ftc.teamcode.Auto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.lazy;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Data.OpmodeStorage;
import org.firstinspires.ftc.teamcode.Data.HardwareMap;
import org.firstinspires.ftc.teamcode.Intake;
import org.firstinspires.ftc.teamcode.SLS_Classes.AprilTagVisionSLS;
import org.firstinspires.ftc.teamcode.Shooter;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.concurrent.atomic.AtomicBoolean;


@Autonomous(name = "Blue 1", group = "Autonomous")
public class Blue_1 extends LinearOpMode {

    // ---------------------------------------------------------
    // HARDWARE
    // ---------------------------------------------------------

    private Follower follower;
    private Intake intake;
    private Shooter shooter;
    private AprilTagVisionSLS visionSLS;

    // ---------------------------------------------------------
    // AUTONOMOUS SETTINGS
    // ---------------------------------------------------------

    // Start emergency parking with approximately 6 seconds remaining.
    private static final double PARK_TRIGGER_SECONDS = 24.0;
    private static final double SHOOTER_NOMINAL_VOLTAGE = 12.0;
    private static final double SHOOTING_POSITION_TOLERANCE = 4.0;
    private static final int TAG_SCAN_TIMEOUT_MS = 1000;
    private static final int TAG_ID = 43;

    // ---------------------------------------------------------
    // PATH DEFINITIONS
    // ---------------------------------------------------------
    private final Red1Paths paths = new Red1Paths();

    public class Red1Paths {

        private final PoseFactory poseFactory = PoseFactory.degrees();

        private final Pose start = poseFactory.of(86.5196, 132.298, 90);
        private final Pose shoot = poseFactory.of(85.9647, 118.6804, 90);
        private final Pose flowerStart = poseFactory.of(85.9647, 118.6804, 90);
        private final Pose flower = poseFactory.of(127.1419, 90.9577, 0);
        private final Pose flowerControl1 = poseFactory.of(101.0638, 124.6718, 0);
        private final Pose flowerControl2 = poseFactory.of(112.6372, 89.2613, 0);
        private final Pose shoot2Start = poseFactory.of(127.1419, 90.9577, 0);
        private final Pose shoot2 = poseFactory.of(85.6885, 118.6526, 90);
        private final Pose shoot2Control1 = poseFactory.of(112.5455, 88.7721, 0);
        private final Pose shoot2Control2 = poseFactory.of(100.2825, 124.0322, 0);
        private final Pose park = poseFactory.of(131.0053, 47.4485, 90);
        private final Pose parkControl1 = poseFactory.of(115.1021, 114.8181, 0);




        // -----------------------------------------------------
        // NORMAL PATHS
        // -----------------------------------------------------

        public Pose startPose() {
            return start;
        }

        public Path shoot() {
            return Paths.line(start, shoot)
                    .constant(shoot);
        }

        public Path flower() {
            return Paths.curve(
                    flowerStart,
                    flowerControl1,
                    flowerControl2,
                    flower
            ).linear(flowerStart, flower);
        }

        public Path shoot2() {
            return Paths.curve(
                    shoot2Start,
                    shoot2Control1,
                    shoot2Control2,
                    shoot2
            ).linear(shoot2Start, shoot2);
        }

        // Normal curved parking path
        public Path park() {
            return Paths.curve(
                    shoot2,
                    parkControl1,
                    park
            ).constant(park);
        }


        // -----------------------------------------------------
        // EMERGENCY PARKING PATH
        // -----------------------------------------------------

        public Path parkFromCurrentPose() {

            // Get the robot's actual position when this
            // method is called.
            Pose currentPose = follower.pose();

            // Generate a new path from its current position
            // directly to the parking position.
            return Paths.line(currentPose, park)
                    .linear(currentPose, park);
        }

        public boolean isAtShootingPosition() {

            Pose currentPose = follower.pose();

            double distanceToShoot1 = Math.hypot(
                    currentPose.x() - shoot.x(),
                    currentPose.y() - shoot.y()
            );

            double distanceToShoot2 = Math.hypot(
                    currentPose.x() - shoot2.x(),
                    currentPose.y() - shoot2.y()
            );

            return distanceToShoot1 <= SHOOTING_POSITION_TOLERANCE
                    || distanceToShoot2 <= SHOOTING_POSITION_TOLERANCE;
        }
    }



    // ---------------------------------------------------------
    // AUTONOMOUS ROUTINE
    // ---------------------------------------------------------

    public Command autoRoutine() {

        // Tracks whether the autonomous was interrupted
        // specifically because the parking timer expired.
        AtomicBoolean emergencyParking = new AtomicBoolean(false);
        AtomicBoolean secondVolleyAllowed = new AtomicBoolean(false);

        // -----------------------------------------------------
        // MAIN AUTONOMOUS
        // -----------------------------------------------------

        Command mainRoutine = sequential(

                // Start spinning up the shooter and activate intake
                instant(() -> shooter.spinUp()),
                instant(() -> intake.start()),

                // Drive to the first shooting position
                follow(follower, paths.shoot()),

                // Start firing
                instant(() -> shooter.startContinuousFiring()),

                // Wait until no balls are detected
                waitUntil(() -> !intake.atleastOneBallOwned()),

                // Stop firing
                instant(() -> shooter.stopContinuousFiring()),

                instant(() -> intake.EnableFlowerScooper()),

                // Collect another set of balls
                follow(follower, paths.flower()),

                waitMs(6000),

                // Return to the shooting position
                follow(follower, paths.shoot2()),

                // Disable flower scooper
                instant(() -> intake.DisableFlowerScooper()),

// -----------------------------------------------------
// CHECK WHETHER SECOND VOLLEY IS NECESSARY
// -----------------------------------------------------

// Scan for AprilTag 30 for up to 1 second.
// The scan ends immediately if the tag is detected.
                race(

                        waitUntil(() -> {
                            if (visionSLS.isTagVisible(TAG_ID)) {
                                secondVolleyAllowed.set(true);
                                return true;
                            }

                            return false;
                        }),

                        waitMs(TAG_SCAN_TIMEOUT_MS)
                ),

                // -----------------------------------------------------
                // SECOND VOLLEY DECISION
                // -----------------------------------------------------

                conditional(

                        // Condition: Was AprilTag 30 detected?
                        secondVolleyAllowed::get,

                        // TRUE: Fire second volley
                        sequential(

                                instant(() -> shooter.startContinuousFiring()),

                                waitUntil(() -> !intake.atleastOneBallOwned()),

                                instant(() -> shooter.stopContinuousFiring())
                        ),

                        // FALSE: Skip second volley
                        instant(() -> {})
                )

        );


        // -----------------------------------------------------
        // PARKING TIMER
        // -----------------------------------------------------

        Command parkingTimer = sequential(

                // Wait until the emergency parking threshold
                waitUntil(() ->
                        getRuntime() >= PARK_TRIGGER_SECONDS
                ),

                // Mark that emergency parking was triggered
                instant(() -> emergencyParking.set(true))
        );


        // -----------------------------------------------------
        // COMBINED AUTONOMOUS
        // -----------------------------------------------------

        return sequential(

                // Whichever finishes first wins:
                // 1. Normal autonomous completion
                // 2. Emergency parking timer
                race(
                        mainRoutine,
                        parkingTimer
                ),

                // Make sure continuous firing is stopped
                instant(() -> shooter.stopContinuousFiring()),

                // Generate the appropriate parking path
                lazy(() -> {

                    // If emergency parking was triggered at either
                    // shooting position, use the original parking route.
                    if (!emergencyParking.get() || paths.isAtShootingPosition()) {

                        return follow(
                                follower,
                                paths.park()
                        );

                    } else {

                        // Otherwise generate a path from the actual
                        // current robot position.
                        return follow(
                                follower,
                                paths.parkFromCurrentPose()
                        );
                    }
                })
        );
    }


    // ---------------------------------------------------------
    // RUN OPMODE
    // ---------------------------------------------------------

    @Override
    public void runOpMode() {

        Scheduler.reset();

        // Initialize hardware
        HardwareMap.Init(hardwareMap);

        // Configure shooter voltage compensation
        HardwareMap.shooterMotor.setVoltageCompensation(
                HardwareMap.battery::getVoltage,
                SHOOTER_NOMINAL_VOLTAGE
        );

        // Initialize PedroPathing
        follower = Constants.create(hardwareMap);

        // Initialize mechanisms
        shooter = new Shooter(
                HardwareMap.shooterMotor,
                HardwareMap.fireServo
        );

        intake = new Intake(
                HardwareMap.intakeMotor,
                HardwareMap.flouwerScouper,
                HardwareMap.ballDetector
        );

        // Initialize vision
        visionSLS = new AprilTagVisionSLS(HardwareMap.cam);


        // Set initial robot pose
        follower.setPose(paths.startPose());
        follower.update();


        telemetry.addLine("Red 1 initialized");
        telemetry.addData("Emergency parking", "%.1f seconds",
                PARK_TRIGGER_SECONDS);
        telemetry.update();


        waitForStart();

        if (isStopRequested()) return;


        // Reset timer at the beginning of autonomous
        resetRuntime();


        try {

            // Schedule autonomous routine
            schedule(autoRoutine());

            double previousTime = getRuntime();

            while (opModeIsActive()) {

                double currentTime = getRuntime();
                double dt = currentTime - previousTime;

                previousTime = currentTime;


                // Update PedroPathing
                follower.update();


                // Update mechanisms
                shooter.Update(dt);
                intake.Update();


                // Execute Ivy commands
                Scheduler.execute();


                // -------------------------------------------------
                // TELEMETRY
                // -------------------------------------------------

                telemetry.addData(
                        "Autonomous time",
                        "%.2f / 30.00",
                        getRuntime()
                );

                telemetry.addData(
                        "Parking threshold",
                        PARK_TRIGGER_SECONDS
                );

                telemetry.addData(
                        "Emergency parking",
                        getRuntime() >= PARK_TRIGGER_SECONDS
                );

                telemetry.addData(
                        "Shooter state",
                        shooter.getState()
                );

                telemetry.addData(
                        "Shooter RPM",
                        shooter.getCurrentRPM()
                );

                telemetry.addData(
                        "Continuous firing",
                        shooter.isContinuousFiring()
                );

                telemetry.addData(
                        "Balls owned",
                        intake.atleastOneBallOwned()
                );

                telemetry.addData(
                        "X",
                        follower.pose().x()
                );

                telemetry.addData(
                        "Y",
                        follower.pose().y()
                );
                telemetry.addData(
                        "Voltage Compensation",
                        "%.3fx",
                        HardwareMap.shooterMotor.getVoltageCompensation());

                telemetry.addData("Tag seen: ", visionSLS.isTagVisible(TAG_ID));

                telemetry.update();
            }

        } finally {

            // Stop firing regardless of how autonomous ends
            shooter.stopContinuousFiring();

            // Cancel remaining Ivy commands
            Scheduler.reset();

            // Save final autonomous position
            OpmodeStorage.autonomousEndPose = follower.pose();
        }
    }
}
