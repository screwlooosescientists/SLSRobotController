package org.firstinspires.ftc.teamcode.Tuning;

/** Summary of one complete spin-up trial. */
public class FlywheelTrialResult {
    public int trialId;
    public String phase;
    public String candidate;
    public int repeat;
    public boolean reachedReady;
    public int readyLossCount;
    public double timeToReadySeconds = Double.NaN;
    public double maximumOvershootRpm;
    public double maximumRpm;
    public double integratedAbsoluteErrorRpmSeconds;
    public double steadyStateMeanRpm = Double.NaN;
    public double steadyStateStdDevRpm = Double.NaN;
    public double maximumMotorPower;
    public double averageBatteryVoltage;
    public String failureReason = "";
}
