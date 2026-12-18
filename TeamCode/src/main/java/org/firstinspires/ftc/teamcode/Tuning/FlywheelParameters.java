package org.firstinspires.ftc.teamcode.Tuning;

/** Parameter set used by the baseline, profile and optimizer trials. */
public class FlywheelParameters {
    public double kP;
    public double kI;
    public double kD;
    public double kS;
    public double kV;
    public double kA;
    public double maxAccelerationTicksPerSecondSquared;
    public double maxPower;
    public boolean accelerationProfileEnabled;

    public FlywheelParameters(double kP, double kI, double kD,
                              double kS, double kV, double kA,
                              double maxAccelerationTicksPerSecondSquared,
                              double maxPower, boolean accelerationProfileEnabled) {
        this.kP = kP;
        this.kI = kI;
        this.kD = kD;
        this.kS = kS;
        this.kV = kV;
        this.kA = kA;
        this.maxAccelerationTicksPerSecondSquared = maxAccelerationTicksPerSecondSquared;
        this.maxPower = maxPower;
        this.accelerationProfileEnabled = accelerationProfileEnabled;
    }

    public FlywheelParameters copy() {
        return new FlywheelParameters(kP, kI, kD, kS, kV, kA,
                maxAccelerationTicksPerSecondSquared, maxPower, accelerationProfileEnabled);
    }

    public double get(Parameter parameter) {
        switch (parameter) {
            case KP: return kP;
            case KI: return kI;
            case KD: return kD;
            case KS: return kS;
            case KV: return kV;
            case KA: return kA;
            case MAX_ACCELERATION: return maxAccelerationTicksPerSecondSquared;
            default: throw new IllegalArgumentException("Unknown parameter: " + parameter);
        }
    }

    public void set(Parameter parameter, double value) {
        switch (parameter) {
            case KP: kP = value; break;
            case KI: kI = value; break;
            case KD: kD = value; break;
            case KS: kS = value; break;
            case KV: kV = value; break;
            case KA: kA = value; break;
            case MAX_ACCELERATION: maxAccelerationTicksPerSecondSquared = value; break;
            default: throw new IllegalArgumentException("Unknown parameter: " + parameter);
        }
    }

    public enum Parameter { KP, KI, KD, KS, KV, KA, MAX_ACCELERATION }
}
