package org.firstinspires.ftc.teamcode.Tuning;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.Shooter;

import java.io.IOException;

/** Runs repeatable flywheel tests through the same Shooter state machine used by the robot. */
public class FlywheelTrialRunner {
    private final LinearOpMode opMode;
    private final Shooter shooter;
    private final FlywheelCsvLogger logger;
    private final double ticksPerRevolution;
    private final double targetRpm;
    private final double trialTimeoutSeconds;
    private final double postReadySeconds;
    private final double stopThresholdRpm;
    private final double stopStableSeconds;
    private final double stopTimeoutSeconds;
    private final double maxAllowedRpm;
    private int nextTrialId = 1;

    public FlywheelTrialRunner(LinearOpMode opMode,
                               Shooter shooter,
                               FlywheelCsvLogger logger,
                               double ticksPerRevolution,
                               double targetRpm,
                               double trialTimeoutSeconds,
                               double postReadySeconds,
                               double stopThresholdRpm,
                               double stopStableSeconds,
                               double stopTimeoutSeconds,
                               double maxAllowedRpm) {
        this.opMode = opMode;
        this.shooter = shooter;
        this.logger = logger;
        this.ticksPerRevolution = ticksPerRevolution;
        this.targetRpm = targetRpm;
        this.trialTimeoutSeconds = trialTimeoutSeconds;
        this.postReadySeconds = postReadySeconds;
        this.stopThresholdRpm = stopThresholdRpm;
        this.stopStableSeconds = stopStableSeconds;
        this.stopTimeoutSeconds = stopTimeoutSeconds;
        this.maxAllowedRpm = maxAllowedRpm;
    }

    public FlywheelTrialResult runTrial(FlywheelParameters parameters,
                                        String phase,
                                        String candidate,
                                        int repeat) throws IOException {
        FlywheelTrialResult result = new FlywheelTrialResult();
        result.trialId = nextTrialId++;
        result.phase = phase;
        result.candidate = candidate;
        result.repeat = repeat;

        if (!waitUntilStopped()) {
            result.failureReason = opMode.opModeIsActive()
                    ? "Flywheel did not reach the required starting speed before timeout"
                    : "OpMode stopped";
            logger.logTrial(result, parameters);
            return result;
        }

        shooter.configureVelocityController(
                parameters.kP, parameters.kI, parameters.kD,
                parameters.kS, parameters.kV, parameters.kA,
                parameters.maxPower,
                parameters.accelerationProfileEnabled,
                parameters.maxAccelerationTicksPerSecondSquared
        );
        shooter.setTargetRPM(targetRpm);
        shooter.spinUp();

        long startNs = System.nanoTime();
        long previousNs = startNs;
        long postReadyStartNs = -1L;

        double maxOvershoot = 0.0;
        double maxRpm = 0.0;
        double integratedError = 0.0;
        double maxMotorPower = 0.0;
        double batterySum = 0.0;
        int batterySamples = 0;
        double steadySum = 0.0;
        double steadySumSquares = 0.0;
        int steadySamples = 0;
        boolean emergencyLimitExceeded = false;
        boolean wasReady = false;

        while (opMode.opModeIsActive()) {
            long nowNs = System.nanoTime();
            double dt = (nowNs - previousNs) / 1_000_000_000.0;
            previousNs = nowNs;
            if (dt <= 0.0 || dt > 0.5) {
                opMode.idle();
                continue;
            }

            // Important: update Shooter, not the underlying DcMotorSLS directly.
            // This measures READY using the production Shooter state machine.
            shooter.Update(dt);

            double elapsed = (nowNs - startNs) / 1_000_000_000.0;
            double actualRpm = shooter.getCurrentRPM();
            double referenceRpm = shooter.getReferenceRPM();
            double referenceAccelerationRpmPerSecond =
                    shooter.getReferenceAccelerationRPMPerSecond();
            double power = shooter.getMotorPower();
            double batteryVoltage = getBatteryVoltage();

            maxRpm = Math.max(maxRpm, Math.abs(actualRpm));
            // The configured wheel rotation is positive; only count overshoot
            // above the requested positive target.
            maxOvershoot = Math.max(maxOvershoot, actualRpm - targetRpm);
            integratedError += Math.abs(targetRpm - actualRpm) * dt;
            maxMotorPower = Math.max(maxMotorPower, Math.abs(power));
            if (batteryVoltage > 0.0) {
                batterySum += batteryVoltage;
                batterySamples++;
            }

            if (Math.abs(actualRpm) > maxAllowedRpm) {
                emergencyLimitExceeded = true;
                result.failureReason = "Configured maximum RPM limit exceeded";
                shooter.pause();
            }

            logger.logSample(result.trialId, phase, candidate, repeat,
                    elapsed, targetRpm, referenceRpm, actualRpm,
                    referenceAccelerationRpmPerSecond, power, batteryVoltage);

            if (emergencyLimitExceeded) break;

            boolean readyNow = shooter.isReady();
            if (readyNow && !result.reachedReady) {
                result.reachedReady = true;
                result.timeToReadySeconds = elapsed;
                postReadyStartNs = nowNs;
            }

            // Count each transition out of READY once. Re-entering READY is
            // not a second loss; the trial is already marked unstable.
            if (!readyNow && wasReady) {
                result.readyLossCount++;
                result.failureReason = "Shooter left READY during the post-ready measurement window";
                break;
            }
            wasReady = readyNow;

            if (readyNow) {
                steadySum += actualRpm;
                steadySumSquares += actualRpm * actualRpm;
                steadySamples++;

                double postReadyElapsed = (nowNs - postReadyStartNs) / 1_000_000_000.0;
                if (postReadyElapsed >= postReadySeconds) break;
            } else if (elapsed >= trialTimeoutSeconds) {
                result.failureReason = "Timed out before Shooter entered READY";
                break;
            }

            opMode.telemetry.addData("Phase / candidate", "%s / %s", phase, candidate);
            opMode.telemetry.addData("Trial", result.trialId);
            opMode.telemetry.addData("Target RPM", "%.1f", targetRpm);
            opMode.telemetry.addData("Actual RPM", "%.1f", actualRpm);
            opMode.telemetry.addData("Reference RPM", "%.1f", referenceRpm);
            opMode.telemetry.addData("Reference acceleration", "%.1f RPM/s", referenceAccelerationRpmPerSecond);
            opMode.telemetry.addData("Motor power", "%.3f", power);
            opMode.telemetry.addData("Battery voltage", "%.2f V", batteryVoltage);
            opMode.telemetry.addData("Shooter state", shooter.getState());
            opMode.telemetry.addData("Elapsed", "%.2f s", elapsed);
            opMode.telemetry.update();
            opMode.idle();
        }

        shooter.pause();
        result.maximumOvershootRpm = Math.max(0.0, maxOvershoot);
        result.maximumRpm = maxRpm;
        result.integratedAbsoluteErrorRpmSeconds = integratedError;
        result.maximumMotorPower = maxMotorPower;
        result.averageBatteryVoltage = batterySamples == 0 ? 0.0 : batterySum / batterySamples;

        if (result.reachedReady && steadySamples > 0) {
            result.steadyStateMeanRpm = steadySum / steadySamples;
            double variance = steadySumSquares / steadySamples
                    - result.steadyStateMeanRpm * result.steadyStateMeanRpm;
            result.steadyStateStdDevRpm = Math.sqrt(Math.max(0.0, variance));
        }
        if (emergencyLimitExceeded) result.reachedReady = false;
        if (!opMode.opModeIsActive() && result.failureReason.length() == 0) {
            result.failureReason = "OpMode stopped";
        }

        logger.logTrial(result, parameters);
        return result;
    }

    private boolean waitUntilStopped() {
        shooter.pause();
        long startNs = System.nanoTime();
        long belowThresholdSinceNs = -1L;

        while (opMode.opModeIsActive()) {
            long nowNs = System.nanoTime();
            double rpm = Math.abs(shooter.getCurrentRPM());
            if (rpm <= stopThresholdRpm) {
                if (belowThresholdSinceNs < 0L) belowThresholdSinceNs = nowNs;
                double stableFor = (nowNs - belowThresholdSinceNs) / 1_000_000_000.0;
                if (stableFor >= stopStableSeconds) return true;
            } else {
                belowThresholdSinceNs = -1L;
            }

            double elapsed = (nowNs - startNs) / 1_000_000_000.0;
            opMode.telemetry.addData("Preparing trial", "waiting for flywheel to stop");
            opMode.telemetry.addData("Current RPM", "%.1f", rpm);
            opMode.telemetry.addData("Elapsed", "%.1f / %.1f s", elapsed, stopTimeoutSeconds);
            opMode.telemetry.update();
            if (elapsed >= stopTimeoutSeconds) return false;
            opMode.idle();
        }
        return false;
    }

    private double getBatteryVoltage() {
        double lowestPositive = Double.POSITIVE_INFINITY;
        for (VoltageSensor sensor : opMode.hardwareMap.voltageSensor) {
            double voltage = sensor.getVoltage();
            if (voltage > 0.0 && voltage < lowestPositive) lowestPositive = voltage;
        }
        return Double.isInfinite(lowestPositive) ? 0.0 : lowestPositive;
    }
}
