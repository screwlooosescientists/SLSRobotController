
package org.firstinspires.ftc.teamcode.SLS_Classes;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;

public class DcMotorSLS {
    public boolean isBusy() {
        return false;
    }

    public void setMode(DcMotor.RunMode runMode) {
    }

    // --------------------------------------------------
    // CONTROL MODES
    // --------------------------------------------------

    public enum ControlMode {
        OFF,
        MANUAL,
        POSITION,
        VELOCITY
    }

    private ControlMode controlMode = ControlMode.OFF;

    // --------------------------------------------------
    // HARDWARE
    // --------------------------------------------------

    private final DcMotorEx motor;

    // Encoder position source
    private final IntSupplier positionSource;

    // Optional position feed-forward input
    private DoubleSupplier positionFeedforward;

    // --------------------------------------------------
    // GENERAL SETTINGS
    // --------------------------------------------------

    private double maxPower = 1.0;

    private DoubleSupplier batteryVoltageSource;
    private double nominalVoltage = 12.0;

    private static final double MIN_VOLTAGE_SCALE = 0.85;
    private static final double MAX_VOLTAGE_SCALE = 1.20;

    // --------------------------------------------------
    // POSITION PIDF
    // --------------------------------------------------

    private double positionKP = 0.0;
    private double positionKI = 0.0;
    private double positionKD = 0.0;
    private double positionKS = 0.0;

    private double positionIntegral = 0.0;
    private double previousPosition = 0.0;

    private int targetPosition = 0;
    private int positionTolerance = 20;

    private boolean firstPositionUpdate = true;

    // --------------------------------------------------
    // VELOCITY PIDF
    // --------------------------------------------------

    private double velocityKP = 0.0;
    private double velocityKI = 0.0;
    private double velocityKD = 0.0;

    // Velocity feed-forward
    private double velocityKS = 0.0;
    private double velocityKV = 0.0;
    private double velocityKA = 0.0;

    private double velocityIntegral = 0.0;
    private double previousVelocity = 0.0;

    // Final requested velocity, in ticks/s.
    private double targetVelocity = 0.0;

    // Acceleration supplied explicitly in direct mode, in ticks/s^2.
    private double targetAcceleration = 0.0;

    // Optional acceleration-limited reference profile.
    private double referenceVelocity = 0.0;
    private double referenceAcceleration = 0.0;
    private double maxReferenceAcceleration = 0.0;
    private boolean velocityProfileEnabled = false;

    private boolean firstVelocityUpdate = true;

    // --------------------------------------------------
    // CONSTRUCTORS
    // --------------------------------------------------

    /**
     * Constructor using the motor's built-in encoder
     * for both position and velocity.
     */
    public DcMotorSLS(DcMotorEx motor) {

        this.motor = motor;
        this.positionSource = motor::getCurrentPosition;

        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    /**
     * Constructor using the motor's built-in velocity
     * measurement and a separate position encoder.
     */
    public DcMotorSLS(
            DcMotorEx motor,
            IntSupplier positionSource
    ) {

        this.motor = motor;
        this.positionSource = positionSource;

        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    // --------------------------------------------------
    // MAIN UPDATE
    // --------------------------------------------------

    /**
     * Call once per OpMode loop.
     *
     * @param dt Time since previous update, in seconds.
     */
    public void update(double dt) {

        if (dt <= 0.0 || dt > 0.5) {
            return;
        }

        if (controlMode == ControlMode.OFF ||
                controlMode == ControlMode.MANUAL) {
            return;
        }

        switch (controlMode) {

            case POSITION:
                updatePosition(dt);
                break;

            case VELOCITY:
                updateVelocity(dt);
                break;
        }
    }

    // --------------------------------------------------
    // POSITION CONTROL
    // --------------------------------------------------

    private void updatePosition(double dt) {

        if (positionSource == null) {
            throw new IllegalStateException(
                    "Position control requires an encoder."
            );
        }

        double currentPosition = positionSource.getAsInt();

        double error = targetPosition - currentPosition;

        // Proportional
        double p = positionKP * error;

        // Derivative on measurement
        double derivative = 0.0;

        if (!firstPositionUpdate) {
            derivative =
                    -(currentPosition - previousPosition) / dt;
        }

        double d = positionKD * derivative;

        // Static friction compensation
        double staticFF = 0.0;

        if (Math.abs(error) > positionTolerance) {
            staticFF = positionKS * Math.signum(error);
        }

        // Optional mechanism-specific feed-forward
        double customFF = 0.0;

        if (positionFeedforward != null) {
            customFF = positionFeedforward.getAsDouble();
        }

        // Integral candidate
        double integralCandidate =
                positionIntegral + error * dt;

        double i = positionKI * integralCandidate;

        // Total output
        double output = p + i + d + staticFF + customFF;

        // Anti-windup
        boolean saturatedHigh = output > maxPower;
        boolean saturatedLow = output < -maxPower;

        if ((!saturatedHigh && !saturatedLow) ||
                (saturatedHigh && error < 0) ||
                (saturatedLow && error > 0)) {

            positionIntegral = integralCandidate;
        }

        // Recalculate output
        i = positionKI * positionIntegral;

        output = p + i + d + staticFF + customFF;

        motor.setPower(clamp(output, -maxPower, maxPower));

        previousPosition = currentPosition;
        firstPositionUpdate = false;
    }

    /**
     * Set target encoder position.
     */
    public void setTargetPosition(int target) {

        targetPosition = target;

        positionIntegral = 0.0;
        firstPositionUpdate = true;

        controlMode = ControlMode.POSITION;
    }

    /**
     * Configure position PIDF.
     */
    public void setPositionPIDF(
            double kP,
            double kI,
            double kD,
            double kS
    ) {

        positionKP = kP;
        positionKI = kI;
        positionKD = kD;
        positionKS = kS;

        positionIntegral = 0.0;
    }

    /**
     * Configure custom position feed-forward.
     */
    public void setPositionFeedforward(
            DoubleSupplier feedforward
    ) {
        positionFeedforward = feedforward;
    }

    public void setPositionTolerance(int tolerance) {
        positionTolerance = Math.max(0, tolerance);
    }

    public boolean atTarget() {

        if (positionSource == null) {
            return false;
        }

        return Math.abs(
                targetPosition - positionSource.getAsInt()
        ) <= positionTolerance;
    }

    // --------------------------------------------------
    // VELOCITY CONTROL
    // --------------------------------------------------

    private void updateVelocity(double dt) {

        // REV / FTC SDK encoder velocity in ticks per second
        double currentVelocity = motor.getVelocity();

        // In profiled mode, move the controller reference toward the final
        // target at a bounded acceleration. In direct mode, preserve the
        // original controller behaviour.
        double controlVelocity;
        double controlAcceleration;

        if (velocityProfileEnabled) {
            double previousReference = referenceVelocity;
            double difference = targetVelocity - referenceVelocity;
            double maximumChange = maxReferenceAcceleration * dt;
            double change = clamp(difference, -maximumChange, maximumChange);

            referenceVelocity += change;
            referenceAcceleration = (referenceVelocity - previousReference) / dt;

            controlVelocity = referenceVelocity;
            controlAcceleration = referenceAcceleration;
        } else {
            referenceVelocity = targetVelocity;
            referenceAcceleration = targetAcceleration;

            controlVelocity = targetVelocity;
            controlAcceleration = targetAcceleration;
        }

        double error = controlVelocity - currentVelocity;

        // Proportional
        double p = velocityKP * error;

        // Derivative on measurement
        double derivative = 0.0;

        if (!firstVelocityUpdate) {
            derivative =
                    -(currentVelocity - previousVelocity) / dt;
        }

        double d = velocityKD * derivative;

        // Feed-forward
        double staticFF =
                velocityKS * Math.signum(controlVelocity);

        double velocityFF =
                velocityKV * controlVelocity;

        double accelerationFF =
                velocityKA * controlAcceleration;

        // Keep feedforward in the same nominal-voltage units as the PID terms.
        double feedforward =
                staticFF + velocityFF + accelerationFF;

        // Read battery voltage once per update so the output and anti-windup
        // calculations use the same compensation factor.
        double voltageCompensation = getVoltageCompensation();

        // Integral candidate
        double integralCandidate =
                velocityIntegral + error * dt;

        double i = velocityKI * integralCandidate;

        // Compensate the complete PIDF output, not just feedforward.
        double output =
                (p + i + d + feedforward) * voltageCompensation;

        // Anti-windup must check the compensated output because that is the
        // value that will actually be sent to the motor (before clamping).
        boolean saturatedHigh = output > maxPower;
        boolean saturatedLow = output < -maxPower;

        if ((!saturatedHigh && !saturatedLow) ||
                (saturatedHigh && error < 0) ||
                (saturatedLow && error > 0)) {

            velocityIntegral = integralCandidate;
        }

        // Recalculate output using the accepted integral value.
        i = velocityKI * velocityIntegral;

        output =
                (p + i + d + feedforward) * voltageCompensation;

        motor.setPower(clamp(output, -maxPower, maxPower));

        previousVelocity = currentVelocity;
        firstVelocityUpdate = false;
    }

    /**
     *
     * @param voltageSource The object of the battery voltage
     * @param nominalVoltage The norminal voltage of the battery
     */
    public void setVoltageCompensation(
            DoubleSupplier voltageSource,
            double nominalVoltage
    ) {
        if (voltageSource == null) {
            throw new IllegalArgumentException(
                    "Battery voltage source cannot be null."
            );
        }

        if (!Double.isFinite(nominalVoltage) || nominalVoltage <= 0.0) {
            throw new IllegalArgumentException(
                    "Nominal voltage must be positive."
            );
        }

        this.batteryVoltageSource = voltageSource;
        this.nominalVoltage = nominalVoltage;
    }

    /**
     * Set target velocity in ticks per second.
     */
    public void setTargetVelocity(double velocity) {
        setTargetVelocity(velocity, 0.0);
    }

    /**
     * Set target velocity and acceleration.
     *
     * Units:
     * velocity = ticks/second
     * acceleration = ticks/second^2
     */
    public void setTargetVelocity(
            double velocity,
            double acceleration
    ) {

        targetVelocity = velocity;
        targetAcceleration = acceleration;

        referenceVelocity = velocity;
        referenceAcceleration = acceleration;
        velocityProfileEnabled = false;

        velocityIntegral = 0.0;
        previousVelocity = motor.getVelocity();
        firstVelocityUpdate = true;

        controlMode = ControlMode.VELOCITY;
    }

    /**
     * Set a final velocity target using an acceleration-limited reference.
     * Both velocity and acceleration are expressed in encoder ticks/s and
     * ticks/s^2 respectively. The reference starts at the measured speed.
     */
    public void setTargetVelocityProfiled(
            double velocity,
            double maxAcceleration
    ) {
        if (maxAcceleration <= 0.0) {
            throw new IllegalArgumentException("Maximum acceleration must be > 0");
        }

        targetVelocity = velocity;
        targetAcceleration = 0.0;
        referenceVelocity = motor.getVelocity();
        referenceAcceleration = 0.0;
        maxReferenceAcceleration = maxAcceleration;
        velocityProfileEnabled = true;

        velocityIntegral = 0.0;
        previousVelocity = motor.getVelocity();
        firstVelocityUpdate = true;

        controlMode = ControlMode.VELOCITY;
    }

    /**
     * Configure velocity PIDF and feed-forward.
     */
    public void setVelocityPIDF(
            double kP,
            double kI,
            double kD,
            double kS,
            double kV,
            double kA
    ) {

        velocityKP = kP;
        velocityKI = kI;
        velocityKD = kD;

        velocityKS = kS;
        velocityKV = kV;
        velocityKA = kA;

        velocityIntegral = 0.0;
    }

    // --------------------------------------------------
    // MANUAL CONTROL
    // --------------------------------------------------

    /**
     * Directly control motor power.
     */
    public void setPower(double power) {

        controlMode = ControlMode.MANUAL;

        motor.setPower(
                clamp(power, -maxPower, maxPower)
        );
    }

    // --------------------------------------------------
    // GENERAL CONTROL
    // --------------------------------------------------

    public void setMaxPower(double maxPower) {

        this.maxPower = clamp(
                Math.abs(maxPower),
                0.0,
                1.0
        );
    }

    public void setDirection(DcMotor.Direction direction) {
        motor.setDirection(direction);
    }

    public void setZeroPowerBehavior(
            DcMotor.ZeroPowerBehavior behavior
    ) {
        motor.setZeroPowerBehavior(behavior);
    }

    public void stop() {

        controlMode = ControlMode.OFF;
        velocityProfileEnabled = false;
        referenceAcceleration = 0.0;

        motor.setPower(0.0);

        positionIntegral = 0.0;
        velocityIntegral = 0.0;
    }

    // --------------------------------------------------
    // GETTERS
    // --------------------------------------------------

    public ControlMode getControlMode() {
        return controlMode;
    }

    public int getCurrentPosition() {

        if (positionSource == null) {
            throw new IllegalStateException(
                    "No position encoder configured."
            );
        }

        return positionSource.getAsInt();
    }

    public double getTargetVelocity() {
        return targetVelocity;
    }

    /** Returns the reference currently tracked by the velocity controller (ticks/s). */
    public double getReferenceVelocity() {
        return referenceVelocity;
    }

    /** Returns the reference acceleration currently used by kA (ticks/s^2). */
    public double getReferenceAcceleration() {
        return referenceAcceleration;
    }

    public boolean isVelocityProfileEnabled() {
        return velocityProfileEnabled;
    }

    public double getTargetPosition() {
        return targetPosition;
    }

    /**
     * Returns motor velocity in ticks per second
     * using the FTC SDK / REV motor encoder reading.
     */
    public double getCurrentVelocity() {
        return motor.getVelocity();
    }

    public double getPower() {
        return motor.getPower();
    }

    public double getMaxPower() {
        return maxPower;
    }

    // --------------------------------------------------
    // UTILITY
    // --------------------------------------------------

    public double getVoltageCompensation() {

        if (batteryVoltageSource == null) {
            return 1.0;
        }

        double batteryVoltage = batteryVoltageSource.getAsDouble();

        // Protect against invalid voltage readings
        if (!Double.isFinite(batteryVoltage) || batteryVoltage <= 0.0) {
            return 1.0;
        }

        double compensation = nominalVoltage / batteryVoltage;

        // Prevent excessive compensation
        return clamp(
                compensation,
                MIN_VOLTAGE_SCALE,
                MAX_VOLTAGE_SCALE
        );
    }

    private double clamp(
            double value,
            double min,
            double max
    ) {
        return Math.max(min, Math.min(max, value));
    }
}


