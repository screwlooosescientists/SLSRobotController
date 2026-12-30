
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


@Autonomous(name = "Blue 2", group = "Autonomous")
public class Blue_2 extends LinearOpMode {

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

    // Distance tolerance for recognizing shooting positions.
    private static final double SHOOTING_POSITION_TOLERANCE = 4.0;
    private static final int TAG_ID = 39;

    private final Red2Paths paths = new Red2Paths();


    // ---------------------------------------------------------
    // PATH DEFINITIONS
    // ---------------------------------------------------------

    public class Red2Paths {

        private final PoseFactory poseFactory = PoseFactory.degrees();

        // Starting position
        private final Pose start = poseFactory.of(
                78.6807, 8.8193, -90
        );

        // First shooting position
        private final Pose shoot = poseFactory.of(
                84.0101, 22.467, -90
        );

        // Flower collection position
        private final Pose flower = poseFactory.of(
                94.4832, 12.6133, -90
        );

        private final Pose flowerControl1 = poseFactory.of(
                93.3861, 29.6584, 0
        );

        // Second shooting position
        private final Pose shoot2 = poseFactory.of(
                83.9591, 22.1434, -90
        );

        private final Pose shoot2Control1 = poseFactory.of(
                93.3636, 29.8912, 0
        );

        // Parking position
        private final Pose park = poseFactory.of(
                133.2477, 22.6876, -90
        );


        // -----------------------------------------------------
        // NORMAL PATHS
        // -----------------------------------------------------

        public Pose startPose() {
            return start;
        }


        public Path shoot() {
            return Paths.line(start, shoot)
                    .linear(start, shoot);
        }


        public Path flower() {
            return Paths.curve(
                    shoot,
                    flowerControl1,
                    flower
            ).constant(flower);
        }


        public Path shoot2() {
            return Paths.curve(
                    flower,
                    shoot2Control1,
                    shoot2
            ).constant(shoot2);
        }


        // Original parking route
        public Path park() {
            return Paths.line(shoot2, park)
                    .constant(park);
        }


        // -----------------------------------------------------
        // EMERGENCY PARKING PATH
        // -----------------------------------------------------

        public Path parkFromCurrentPose() {

            // Get the robot's actual position.
            Pose currentPose = follower.pose();

            // Generate a path directly to the parking position.
            return Paths.line(currentPose, park)
                    .linear(currentPose, park);
        }


        // -----------------------------------------------------
        // SHOOTING POSITION DETECTION
        // -----------------------------------------------------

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

        // Tracks whether emergency parking was triggered.
        AtomicBoolean emergencyParking = new AtomicBoolean(false);


        // -----------------------------------------------------
        // MAIN AUTONOMOUS
        // -----------------------------------------------------

        Command mainRoutine = sequential(

                // Start spinning up the shooter and activate intake
                instant(() -> shooter.spinUp()),
                instant(() -> intake.start()),


                // -------------------------------------------------
                // FIRST VOLLEY
                // -------------------------------------------------

                // Drive to the first shooting position
                follow(follower, paths.shoot()),

                // Wait until AprilTag 30 becomes visible
                waitUntil(() -> visionSLS.isTagVisible(TAG_ID)),

                // Start first volley
                instant(() -> shooter.startContinuousFiring()),

                // Wait until no balls are detected
                waitUntil(() -> !intake.atleastOneBallOwned()),

                // Stop firing
                instant(() -> shooter.stopContinuousFiring()),


                // -------------------------------------------------
                // FLOWER COLLECTION
                // -------------------------------------------------

                // Enable flower scooper
                instant(() -> intake.EnableFlowerScooper()),

                // Drive to collect the flower
                follow(follower, paths.flower()),

                // Wait for collection
                waitMs(6000),

                // Return to second shooting position
                follow(follower, paths.shoot2()),

                // Disable flower scooper
                instant(() -> intake.DisableFlowerScooper()),


                // -------------------------------------------------
                // SECOND VOLLEY
                // -------------------------------------------------

                // Always start second volley.
                // No camera check required.
                instant(() -> shooter.startContinuousFiring()),

                // Wait until no balls are detected
                waitUntil(() -> !intake.atleastOneBallOwned()),

                // Stop firing
                instant(() -> shooter.stopContinuousFiring())

        );


        // -----------------------------------------------------
        // EMERGENCY PARKING TIMER
        // -----------------------------------------------------

        Command parkingTimer = sequential(

                // Wait until emergency parking threshold
                waitUntil(() ->
                        getRuntime() >= PARK_TRIGGER_SECONDS
                ),

                // Mark emergency parking as triggered
                instant(() -> emergencyParking.set(true))
        );


        // -----------------------------------------------------
        // COMBINED AUTONOMOUS
        // -----------------------------------------------------

        return sequential(

                // Race:
                // 1. Normal autonomous
                // 2. Emergency parking timer
                race(
                        mainRoutine,
                        parkingTimer
                ),

                // Make sure continuous firing is stopped
                instant(() -> shooter.stopContinuousFiring()),

                // Disable flower scooper, including when
                // emergency parking interrupts collection.
                instant(() -> intake.DisableFlowerScooper()),

                // Generate appropriate parking path
                lazy(() -> {

                    // If normal routine finished, or emergency
                    // parking was triggered at a shooting position,
                    // use the original parking route.
                    if (!emergencyParking.get()
                            || paths.isAtShootingPosition()) {

                        return follow(
                                follower,
                                paths.park()
                        );

                    } else {

                        // Otherwise park from actual robot position.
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


        // -----------------------------------------------------
        // HARDWARE INITIALIZATION
        // -----------------------------------------------------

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


        // Initialize AprilTag vision
        visionSLS = new AprilTagVisionSLS(HardwareMap.cam);


        // -----------------------------------------------------
        // INITIAL POSITION
        // -----------------------------------------------------

        follower.setPose(paths.startPose());
        follower.update();


        telemetry.addLine("Red 2 initialized");

        telemetry.addData(
                "Emergency parking",
                "%.1f seconds",
                PARK_TRIGGER_SECONDS
        );

        telemetry.update();


        waitForStart();

        if (isStopRequested()) return;


        // Reset timer at autonomous start
        resetRuntime();


        // -----------------------------------------------------
        // MAIN LOOP
        // -----------------------------------------------------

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
                        "Tag 30 visible",
                        visionSLS.isTagVisible(30)
                );

                telemetry.addData(
                        "At shooting position",
                        paths.isAtShootingPosition()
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
                        HardwareMap.shooterMotor.getVoltageCompensation()
                );

                telemetry.addData("Tag seen: ", visionSLS.isTagVisible(TAG_ID));
                telemetry.update();
            }

        } finally {

            // Stop shooter
            shooter.stopContinuousFiring();

            // Disable flower scooper
            intake.DisableFlowerScooper();

            // Cancel remaining commands
            Scheduler.reset();

            // Save final autonomous position
            OpmodeStorage.autonomousEndPose = follower.pose();
        }
    }
}
