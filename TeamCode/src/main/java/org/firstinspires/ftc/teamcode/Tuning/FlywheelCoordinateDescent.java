package org.firstinspires.ftc.teamcode.Tuning;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bidirectional coordinate-descent optimizer. It caches the score of the
 * current best point instead of re-running that same candidate for every
 * parameter. Every candidate is evaluated using repeated physical trials.
 */
public class FlywheelCoordinateDescent {
    private final LinearOpMode opMode;
    private final FlywheelTrialRunner runner;
    private final int repetitions;
    private final int maximumPasses;

    private static class SearchSpec {
        final FlywheelParameters.Parameter parameter;
        final double minimum;
        final double maximum;
        final double initialStep;
        final double minimumStep;

        SearchSpec(FlywheelParameters.Parameter parameter,
                   double minimum, double maximum,
                   double initialStep, double minimumStep) {
            this.parameter = parameter;
            this.minimum = minimum;
            this.maximum = maximum;
            this.initialStep = initialStep;
            this.minimumStep = minimumStep;
        }
    }

    private static class Aggregate {
        boolean valid;
        double medianTime;
        double medianOvershoot;
        double medianSteadyStdDev;
        double medianIAE;
    }

    public FlywheelCoordinateDescent(LinearOpMode opMode,
                                     FlywheelTrialRunner runner,
                                     int repetitions,
                                     int maximumPasses) {
        this.opMode = opMode;
        this.runner = runner;
        this.repetitions = Math.max(1, repetitions);
        this.maximumPasses = Math.max(1, maximumPasses);
    }

    public FlywheelParameters optimize(FlywheelParameters initial) throws IOException {
        FlywheelParameters best = initial.copy();

        // These are broad starting search windows, not universal motor constants.
        // Review them after measuring the baseline on the actual flywheel.
        List<SearchSpec> specs = new ArrayList<>();
        specs.add(new SearchSpec(FlywheelParameters.Parameter.KP, 0.0, 0.00028, 0.0000175, 0.000004375));
        specs.add(new SearchSpec(FlywheelParameters.Parameter.KI, 0.0, 0.000028, 0.00000175, 0.0000004375));
        specs.add(new SearchSpec(FlywheelParameters.Parameter.KD, 0.0, 0.00005, 0.000005, 0.00000125));
        specs.add(new SearchSpec(FlywheelParameters.Parameter.KS, 0.0, 0.40, 0.02, 0.005));
        specs.add(new SearchSpec(FlywheelParameters.Parameter.KV, 0.0, 0.0020, 0.00010, 0.000025));
        specs.add(new SearchSpec(FlywheelParameters.Parameter.KA, 0.0, 0.00020, 0.00001, 0.0000025));
        specs.add(new SearchSpec(FlywheelParameters.Parameter.MAX_ACCELERATION, 500.0, 20000.0, 1000.0, 250.0));

        double[] steps = new double[specs.size()];
        for (int i = 0; i < specs.size(); i++) {
            steps[i] = specs.get(i).initialStep;
        }

        opMode.telemetry.addLine("Evaluating initial profiled controller...");
        opMode.telemetry.update();
        Aggregate bestScore = evaluate(best, "INITIAL_PROFILE");
        if (!opMode.opModeIsActive()) return best;
        if (!bestScore.valid) {
            throw new IllegalStateException(
                    "The initial acceleration-profile candidate failed to reach READY " +
                    "consistently. Check the baseline/profile data before optimizing."
            );
        }

        int candidateCounter = 1;
        for (int pass = 1; pass <= maximumPasses && opMode.opModeIsActive(); pass++) {
            boolean anyImprovementThisPass = false;

            opMode.telemetry.addLine("Starting optimizer pass " + pass + " / " + maximumPasses);
            opMode.telemetry.update();

            for (int i = 0; i < specs.size() && opMode.opModeIsActive(); i++) {
                SearchSpec spec = specs.get(i);
                FlywheelParameters.Parameter parameter = spec.parameter;
                double currentValue = best.get(parameter);
                double step = steps[i];

                double plusValue = clamp(currentValue + step, spec.minimum, spec.maximum);
                double minusValue = clamp(currentValue - step, spec.minimum, spec.maximum);

                Aggregate winningScore = bestScore;
                double winningValue = currentValue;

                if (Math.abs(plusValue - currentValue) > 1e-15) {
                    FlywheelParameters plus = best.copy();
                    plus.set(parameter, plusValue);
                    Aggregate plusResult = evaluate(plus,
                            parameter.name() + "_P" + pass + "_PLUS_" + candidateCounter++);
                    if (isBetter(plusResult, winningScore)) {
                        winningScore = plusResult;
                        winningValue = plusValue;
                    }
                }
                if (!opMode.opModeIsActive()) break;

                if (Math.abs(minusValue - currentValue) > 1e-15) {
                    FlywheelParameters minus = best.copy();
                    minus.set(parameter, minusValue);
                    Aggregate minusResult = evaluate(minus,
                            parameter.name() + "_P" + pass + "_MINUS_" + candidateCounter++);
                    if (isBetter(minusResult, winningScore)) {
                        winningScore = minusResult;
                        winningValue = minusValue;
                    }
                }
                if (!opMode.opModeIsActive()) break;

                if (Math.abs(winningValue - currentValue) > 1e-15) {
                    best.set(parameter, winningValue);
                    bestScore = winningScore;
                    anyImprovementThisPass = true;
                } else {
                    steps[i] *= 0.5;
                }

                opMode.telemetry.addData("Optimizer pass", pass);
                opMode.telemetry.addData("Parameter", parameter.name());
                opMode.telemetry.addData("Selected value", best.get(parameter));
                opMode.telemetry.addData("Step", steps[i]);
                opMode.telemetry.addData("Best median READY", String.format(
                        java.util.Locale.US, "%.3f s", bestScore.medianTime));
                opMode.telemetry.update();
            }

            boolean allStepsSmall = true;
            for (int i = 0; i < steps.length; i++) {
                if (steps[i] > specs.get(i).minimumStep) {
                    allStepsSmall = false;
                    break;
                }
            }
            if (!anyImprovementThisPass && allStepsSmall) break;
        }

        return best;
    }

    private Aggregate evaluate(FlywheelParameters candidate, String candidateName) throws IOException {
        List<FlywheelTrialResult> results = new ArrayList<>();
        for (int repeat = 1; repeat <= repetitions && opMode.opModeIsActive(); repeat++) {
            results.add(runner.runTrial(candidate, "OPTIMIZE", candidateName, repeat));
        }

        Aggregate aggregate = new Aggregate();
        aggregate.valid = results.size() == repetitions;
        List<Double> times = new ArrayList<>();
        List<Double> overshoots = new ArrayList<>();
        List<Double> variations = new ArrayList<>();
        List<Double> iaes = new ArrayList<>();

        for (FlywheelTrialResult result : results) {
            if (!result.reachedReady || result.readyLossCount > 0
                    || Double.isNaN(result.timeToReadySeconds)
                    || Double.isNaN(result.steadyStateStdDevRpm)) {
                aggregate.valid = false;
            } else {
                times.add(result.timeToReadySeconds);
                overshoots.add(result.maximumOvershootRpm);
                variations.add(result.steadyStateStdDevRpm);
                iaes.add(result.integratedAbsoluteErrorRpmSeconds);
            }
        }

        if (aggregate.valid) {
            aggregate.medianTime = median(times);
            aggregate.medianOvershoot = median(overshoots);
            aggregate.medianSteadyStdDev = median(variations);
            aggregate.medianIAE = median(iaes);
        }
        return aggregate;
    }

    private boolean isBetter(Aggregate candidate, Aggregate current) {
        if (candidate == null || !candidate.valid) return false;
        if (current == null || !current.valid) return true;

        // Primary objective: time to READY. Near ties use overshoot,
        // steady-state variation and integrated error as tie-breakers.
        double timeDifference = candidate.medianTime - current.medianTime;
        if (timeDifference < -0.02) return true;
        if (timeDifference > 0.02) return false;

        if (candidate.medianOvershoot < current.medianOvershoot - 1.0) return true;
        if (candidate.medianOvershoot > current.medianOvershoot + 1.0) return false;

        if (candidate.medianSteadyStdDev < current.medianSteadyStdDev - 0.5) return true;
        if (candidate.medianSteadyStdDev > current.medianSteadyStdDev + 0.5) return false;

        return candidate.medianIAE < current.medianIAE;
    }

    private double median(List<Double> values) {
        List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        int middle = sorted.size() / 2;
        if (sorted.size() % 2 == 1) return sorted.get(middle);
        return (sorted.get(middle - 1) + sorted.get(middle)) / 2.0;
    }

    private double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
