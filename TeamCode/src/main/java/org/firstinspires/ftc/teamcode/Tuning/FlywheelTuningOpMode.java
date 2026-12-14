package org.firstinspires.ftc.teamcode.Tuning;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.Shooter;
import org.firstinspires.ftc.teamcode.SLS_Classes.DcMotorSLS;

import java.io.IOException;

/**
 * Tuning OpMode that drives the actual Shooter wrapper and its READY state
 * machine. The firing servo is intentionally not initialized or actuated.
 */
@Autonomous(name = "Flywheel Controller Optimizer", group = "Tuning")
public class FlywheelTuningOpMode extends LinearOpMode {

    // Set this to the exact motor configuration name in the Robot Controller.
    private static final String FLYWHEEL_MOTOR_NAME = "Shooter";

    // Must match Shooter.TICKS_PER_REV and the encoder behind getVelocity().
    private static final double TICKS_PER_REVOLUTION = Shooter.getTicksPerRevolution();
    private static final double TARGET_RPM = 2600.0;

    // SAFETY: deliberately left unset. Set only after validating the mechanical
    // speed limit of the actual motor, flywheel, shaft, coupler and assembly.
    private static final double MAX_ALLOWED_RPM = 3000;

    private static final double TRIAL_TIMEOUT_SECONDS = 5.0;
    private static final double POST_READY_RECORD_SECONDS = 0.60;

    private static final double ZERO_SPEED_THRESHOLD_RPM = 50.0;
    private static final double ZERO_SPEED_STABLE_SECONDS = 0.30;
    private static final double ZERO_SPEED_TIMEOUT_SECONDS = 8.0;

    // More repetitions for portfolio comparison; fewer for the large search.
    private static final int BASELINE_REPETITIONS = 5;
    private static final int PROFILE_REPETITIONS = 3;
    private static final int OPTIMIZER_REPETITIONS = 2;
    private static final int FINAL_VALIDATION_REPETITIONS = 5;
    private static final int OPTIMIZER_PASSES = 2;
    private static final double MAX_MOTOR_POWER = 1.0;

    @Override
    public void runOpMode() throws InterruptedException {
        final Shooter shooter;

        try {
            DcMotorEx hardwareMotor = hardwareMap.get(
                    DcMotorEx.class, FLYWHEEL_MOTOR_NAME
            );
            DcMotorSLS flywheelMotor = new DcMotorSLS(hardwareMotor);
            shooter = new Shooter(flywheelMotor); // no fire servo required for tuning
        } catch (RuntimeException e) {
            telemetry.addLine("Could not initialize flywheel motor.");
            telemetry.addData("Configured hardware name", FLYWHEEL_MOTOR_NAME);
            telemetry.addData("Error", e.getMessage());
            telemetry.update();
            return;
        }

        if (TICKS_PER_REVOLUTION <= 0.0 || MAX_ALLOWED_RPM <= TARGET_RPM) {
            telemetry.addLine("CONFIGURATION REQUIRED - DO NOT START THE FLYWHEEL");
            telemetry.addData("Ticks/revolution", TICKS_PER_REVOLUTION);
            telemetry.addData("Target RPM", TARGET_RPM);
            telemetry.addData("Maximum allowed RPM", MAX_ALLOWED_RPM);
            telemetry.addLine("Set MAX_ALLOWED_RPM to a validated mechanical ceiling above the target.");
            telemetry.update();
            while (!isStopRequested()) idle();
            return;
        }

        final FlywheelCsvLogger logger;
        try {
            logger = new FlywheelCsvLogger(hardwareMap.appContext);
        } catch (IOException e) {
            telemetry.addLine("Could not create CSV log files.");
            telemetry.addData("Error", e.getMessage());
            telemetry.update();
            shooter.pause();
            return;
        }

        FlywheelTrialRunner runner = new FlywheelTrialRunner(
                this,
                shooter,
                logger,
                TICKS_PER_REVOLUTION,
                TARGET_RPM,
                TRIAL_TIMEOUT_SECONDS,
                POST_READY_RECORD_SECONDS,
                ZERO_SPEED_THRESHOLD_RPM,
                ZERO_SPEED_STABLE_SECONDS,
                ZERO_SPEED_TIMEOUT_SECONDS,
                MAX_ALLOWED_RPM
        );

        FlywheelParameters baseline = new FlywheelParameters(
                0.00007,     // kP: current Shooter settings
                0.000007,    // kI
                0.0,         // kD
                0.08,        // kS
                0.00040,     // kV
                0.0,         // kA: direct baseline has no acceleration reference
                5000.0,      // profile acceleration starting value (ticks/s^2)
                MAX_MOTOR_POWER,
                false        // Original direct-target behaviour
        );

        FlywheelParameters profileStartingPoint = baseline.copy();
        profileStartingPoint.accelerationProfileEnabled = true;
        profileStartingPoint.kA = 0.0;

        telemetry.addLine("Flywheel tuning setup");
        telemetry.addData("Motor", FLYWHEEL_MOTOR_NAME);
        telemetry.addData("Target RPM", TARGET_RPM);
        telemetry.addData("Ticks/rev", TICKS_PER_REVOLUTION);
        telemetry.addData("Shooter READY tolerance", "±%.0f RPM", Shooter.getReadyToleranceRPM());
        telemetry.addData("Shooter READY stability", "%.2f s", Shooter.getReadyStableTimeSeconds());
        telemetry.addData("Output folder", logger.getOutputDirectory().getAbsolutePath());
        telemetry.addLine("Remove balls from the feeder and keep everyone clear of the flywheel.");
        telemetry.addLine("Baseline -> profiled starting point -> coordinate descent -> final validation");
        telemetry.addLine("Press START only after checking the mechanical RPM limit and test area.");
        telemetry.update();

        waitForStart();
        if (isStopRequested()) {
            shooter.pause();
            closeLogger(logger);
            return;
        }

        try {
            telemetry.addLine("Collecting baseline trials...");
            telemetry.update();
            runRepeated(runner, baseline, "BASELINE", "CURRENT_TUNING", BASELINE_REPETITIONS);
            if (!opModeIsActive()) return;

            telemetry.addLine("Testing acceleration-profile starting point...");
            telemetry.update();
            runRepeated(runner, profileStartingPoint, "PROFILE_START", "PROFILE_WITHOUT_KA", PROFILE_REPETITIONS);
            if (!opModeIsActive()) return;

            telemetry.addLine("Starting coordinate-descent optimization...");
            telemetry.update();
            FlywheelCoordinateDescent optimizer = new FlywheelCoordinateDescent(
                    this, runner, OPTIMIZER_REPETITIONS, OPTIMIZER_PASSES
            );
            FlywheelParameters best = optimizer.optimize(profileStartingPoint);
            if (!opModeIsActive()) return;

            logger.writeBestParameters(best);

            telemetry.addLine("Optimization complete. Running final validation...");
            telemetry.update();
            runRepeated(runner, best, "FINAL_VALIDATION", "OPTIMIZED", FINAL_VALIDATION_REPETITIONS);

            telemetry.addLine("TUNING FINISHED");
            telemetry.addData("Best kP", best.kP);
            telemetry.addData("Best kI", best.kI);
            telemetry.addData("Best kD", best.kD);
            telemetry.addData("Best kS", best.kS);
            telemetry.addData("Best kV", best.kV);
            telemetry.addData("Best kA", best.kA);
            telemetry.addData("Max acceleration", best.maxAccelerationTicksPerSecondSquared);
            telemetry.addData("CSV folder", logger.getOutputDirectory().getAbsolutePath());
            telemetry.update();

            while (opModeIsActive()) idle();
        } catch (IOException | RuntimeException e) {
            telemetry.addLine("Logging/optimization error");
            telemetry.addData("Error", e.getMessage());
            telemetry.update();
        } finally {
            shooter.pause();
            closeLogger(logger);
        }
    }

    private void runRepeated(FlywheelTrialRunner runner,
                             FlywheelParameters parameters,
                             String phase,
                             String candidate,
                             int repetitions) throws IOException {
        for (int repeat = 1; repeat <= repetitions && opModeIsActive(); repeat++) {
            runner.runTrial(parameters, phase, candidate, repeat);
        }
    }

    private void closeLogger(FlywheelCsvLogger logger) {
        try {
            logger.close();
        } catch (IOException ignored) {
            // Preserve the original test/logging error if one has already occurred.
        }
    }
}
