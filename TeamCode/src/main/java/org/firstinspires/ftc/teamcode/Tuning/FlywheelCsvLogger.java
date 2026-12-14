package org.firstinspires.ftc.teamcode.Tuning;

import android.content.Context;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Writes raw loop samples and per-trial summaries to separate CSV files. */
public class FlywheelCsvLogger implements AutoCloseable {
    private final BufferedWriter sampleWriter;
    private final BufferedWriter trialWriter;
    private final File outputDirectory;
    private int sampleCounter = 0;

    public FlywheelCsvLogger(Context context) throws IOException {
        File base = context.getExternalFilesDir(null);
        if (base == null) base = context.getFilesDir();
        outputDirectory = new File(base, "FlywheelTuning");
        if (!outputDirectory.exists() && !outputDirectory.mkdirs()) {
            throw new IOException("Could not create output directory: " + outputDirectory);
        }

        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File sampleFile = new File(outputDirectory, "flywheel_samples_" + stamp + ".csv");
        File trialFile = new File(outputDirectory, "flywheel_trials_" + stamp + ".csv");

        sampleWriter = new BufferedWriter(new FileWriter(sampleFile));
        trialWriter = new BufferedWriter(new FileWriter(trialFile));

        sampleWriter.write("trial_id,phase,candidate,repeat,elapsed_s,target_rpm,reference_rpm,actual_rpm,reference_accel_rpm_s,error_rpm,motor_power,battery_v\n");
        trialWriter.write("trial_id,phase,candidate,repeat,reached_ready,ready_loss_count,time_to_ready_s,max_overshoot_rpm,max_rpm,iae_rpm_s,steady_mean_rpm,steady_stddev_rpm,max_motor_power,avg_battery_v,failure_reason,kP,kI,kD,kS,kV,kA,max_accel_ticks_s2,max_power,profile_enabled\n");
        sampleWriter.flush();
        trialWriter.flush();
    }

    public File getOutputDirectory() { return outputDirectory; }

    public void logSample(int trialId, String phase, String candidate, int repeat,
                          double elapsedSeconds, double targetRpm, double referenceRpm,
                          double actualRpm, double referenceAccelerationRpmPerSecond,
                          double motorPower, double batteryVoltage) throws IOException {
        sampleWriter.write(String.format(Locale.US,
                "%d,%s,%s,%d,%.5f,%.3f,%.3f,%.3f,%.3f,%.3f,%.4f,%.3f\n",
                trialId, clean(phase), clean(candidate), repeat, elapsedSeconds,
                targetRpm, referenceRpm, actualRpm, referenceAccelerationRpmPerSecond,
                targetRpm - actualRpm, motorPower, batteryVoltage));
        sampleCounter++;
        if (sampleCounter % 25 == 0) sampleWriter.flush();
    }

    public void logTrial(FlywheelTrialResult r, FlywheelParameters p) throws IOException {
        trialWriter.write(String.format(Locale.US,
                "%d,%s,%s,%d,%s,%d,%.5f,%.3f,%.3f,%.5f,%.3f,%.3f,%.4f,%.3f,%s,%.9f,%.9f,%.9f,%.9f,%.9f,%.9f,%.3f,%.3f,%s\n",
                r.trialId, clean(r.phase), clean(r.candidate), r.repeat,
                r.reachedReady ? "true" : "false", r.readyLossCount,
                r.timeToReadySeconds, r.maximumOvershootRpm, r.maximumRpm,
                r.integratedAbsoluteErrorRpmSeconds,
                r.steadyStateMeanRpm, r.steadyStateStdDevRpm,
                r.maximumMotorPower, r.averageBatteryVoltage,
                clean(r.failureReason), p.kP, p.kI, p.kD, p.kS, p.kV, p.kA,
                p.maxAccelerationTicksPerSecondSquared, p.maxPower,
                p.accelerationProfileEnabled ? "true" : "false"));
        trialWriter.flush();
        sampleWriter.flush();
    }

    public void writeBestParameters(FlywheelParameters p) throws IOException {
        File file = new File(outputDirectory, "best_flywheel_parameters.txt");
        BufferedWriter writer = new BufferedWriter(new FileWriter(file));
        try {
            writer.write("Copy these values into your shooter configuration.\n");
            writer.write(String.format(Locale.US, "kP=%.12f\nkI=%.12f\nkD=%.12f\nkS=%.12f\nkV=%.12f\nkA=%.12f\n",
                    p.kP, p.kI, p.kD, p.kS, p.kV, p.kA));
            writer.write(String.format(Locale.US, "maxAccelerationTicksPerSecondSquared=%.3f\nmaxPower=%.3f\nprofileEnabled=%s\n",
                    p.maxAccelerationTicksPerSecondSquared, p.maxPower,
                    p.accelerationProfileEnabled ? "true" : "false"));
        } finally {
            writer.close();
        }
    }

    private String clean(String value) {
        if (value == null) return "";
        return value.replace(',', ';').replace('\n', ' ').replace('\r', ' ');
    }

    @Override
    public void close() throws IOException {
        sampleWriter.flush();
        trialWriter.flush();
        sampleWriter.close();
        trialWriter.close();
    }
}
