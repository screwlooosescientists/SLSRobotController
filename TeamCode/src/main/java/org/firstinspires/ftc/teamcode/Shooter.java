package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.SLS_Classes.DcMotorSLS;

/**
 * Shooter wrapper used by both the normal robot code and the flywheel tuner.
 * Passing a null fire servo is allowed for tuning-only operation.
 */
public class Shooter {

    private final DcMotorSLS outtakeMotor;
    private final Servo fireServo;

    // Must match the encoder used by DcMotorEx.getVelocity().
    private static final double TICKS_PER_REV = 28.0;

    private double targetRPM = 2510;
    private double maxSpeed = 1.0;

    // Same READY requirement as the production shooter.
    private static final double READY_TOLERANCE_RPM = 50;
    private static final double READY_STABLE_TIME = 0.2;

    private double readyTimer = 0.0;

    private enum ShooterState {
        IDLE,
        SPIN_UP,
        READY
    }

    private ShooterState currentState = ShooterState.IDLE;

    //Autonomous variables
    // Continuous firing control
    private boolean continuousFiring = false;
    private boolean isFiring = false;

    private double firingTimer = 0.0;

    private static final double FIRE_DURATION = 0.4;
    private static final double FIRE_INTERVAL = 0.3;

    // Default velocity-controller parameters.
    private double kP = 0.000075;
    private double kI = 0.000007;
    private double kD = 0.0;
    private double kS = 0.08;
    private double kV = 0.000415;
    private double kA = 0.0;

    // Optional acceleration-limited reference profile.
    private boolean accelerationProfileEnabled = false;
    private double maxReferenceAcceleration = 5000.0; // ticks/s^2

    /** Normal production constructor. */
    public Shooter(DcMotorSLS shooterMotor, Servo fireServo) {
        this.outtakeMotor = shooterMotor;
        this.fireServo = fireServo;

        applyControllerConfiguration();
        outtakeMotor.stop();
    }

    /** Tuning constructor: no firing servo is needed or actuated. */
    public Shooter(DcMotorSLS shooterMotor) {
        this(shooterMotor, null);
    }

    private void applyControllerConfiguration() {
        outtakeMotor.setVelocityPIDF(kP, kI, kD, kS, kV, kA);
        outtakeMotor.setMaxPower(maxSpeed);
        outtakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    // --------------------------------------------------
    // UNIT CONVERSION
    // --------------------------------------------------

    private double ticksPerSecondToRPM(double ticksPerSecond) {
        return (ticksPerSecond * 60.0) / TICKS_PER_REV;
    }

    private double rpmToTicksPerSecond(double rpm) {
        return (rpm * TICKS_PER_REV) / 60.0;
    }

    // --------------------------------------------------
    // COMMANDS
    // --------------------------------------------------

    public void fire() {
        if (fireServo != null) {
            fireServo.setPosition(0.25);
        }
    }

    public void stopFire() {
        if (fireServo != null) {
            fireServo.setPosition(0.0);
        }
    }

    private void commandVelocityTarget() {
        double targetTicksPerSecond = rpmToTicksPerSecond(targetRPM);

        if (accelerationProfileEnabled) {
            outtakeMotor.setTargetVelocityProfiled(
                    targetTicksPerSecond,
                    maxReferenceAcceleration
            );
        } else {
            // Preserve the original direct-target controller behaviour.
            outtakeMotor.setTargetVelocity(targetTicksPerSecond);
        }
    }

    public void spinUp() {
        if (currentState == ShooterState.IDLE) {
            commandVelocityTarget();
            readyTimer = 0.0;
            currentState = ShooterState.SPIN_UP;
        }
    }

    public void pause() {
        stopContinuousFiring();
        currentState = ShooterState.IDLE;
        readyTimer = 0.0;
        outtakeMotor.stop();
    }

    public void setTargetRPM(double rpm) {
        targetRPM = Math.max(0.0, rpm);

        if (currentState != ShooterState.IDLE) {
            commandVelocityTarget();
            readyTimer = 0.0;
            currentState = ShooterState.SPIN_UP;
        }
    }

    public void setMaxSpeed(double speed) {
        maxSpeed = Math.max(0.0, Math.min(1.0, speed));
        outtakeMotor.setMaxPower(maxSpeed);
    }

    /**
     * Configure all velocity-controller parameters for one tuning candidate.
     * The acceleration profile is disabled for baseline trials and enabled
     * for profiled trials.
     */
    public void configureVelocityController(
            double newKP,
            double newKI,
            double newKD,
            double newKS,
            double newKV,
            double newKA,
            double newMaxPower,
            boolean useAccelerationProfile,
            double maxAccelerationTicksPerSecondSquared
    ) {
        if (currentState != ShooterState.IDLE) {
            pause();
        }

        kP = newKP;
        kI = newKI;
        kD = newKD;
        kS = newKS;
        kV = newKV;
        kA = newKA;

        maxSpeed = Math.max(0.0, Math.min(1.0, newMaxPower));
        accelerationProfileEnabled = useAccelerationProfile;
        maxReferenceAcceleration = maxAccelerationTicksPerSecondSquared;

        if (accelerationProfileEnabled && maxReferenceAcceleration <= 0.0) {
            throw new IllegalArgumentException(
                    "Maximum reference acceleration must be positive when the profile is enabled."
            );
        }

        applyControllerConfiguration();
    }

    //--------------------------------------------------
    // AUTONOMOUS METHODS
    //--------------------------------------------------

    /**
     * Starts continuous firing.
     * Fires whenever the flywheel is READY.
     */
    public void startContinuousFiring() {
        if (fireServo == null) return;

        continuousFiring = true;
        isFiring = false;

        // Allow the first shot immediately when READY.
        firingTimer = FIRE_INTERVAL;
    }

    /**
     * Stops continuous firing and retracts the firing servo.
     */
    public void stopContinuousFiring() {
        continuousFiring = false;
        isFiring = false;
        firingTimer = 0.0;

        stopFire();
    }

    /**
     * Updates the continuous firing mechanism.
     */
    private void updateContinuousFiring(double dt) {

        if (!continuousFiring || fireServo == null) {
            return;
        }

        firingTimer += dt;

        // Currently extending the firing mechanism.
        if (isFiring) {

            if (firingTimer >= FIRE_DURATION) {
                stopFire();

                isFiring = false;
                firingTimer = 0.0;
            }

            return;
        }

        // Only fire when the flywheel is ready.
        if (currentState == ShooterState.READY &&
                firingTimer >= FIRE_INTERVAL) {

            fire();

            isFiring = true;
            firingTimer = 0.0;
        }
    }

    public boolean isContinuousFiring() {
        return continuousFiring;
    }

    // --------------------------------------------------
    // UPDATE / STATE MACHINE
    // --------------------------------------------------

    public void Update(double dt) {
        if (dt <= 0.0 || dt > 0.5) {
            return;
        }

        switch (currentState) {
            case IDLE:
                // No controller update while stopped.
                break;

            case SPIN_UP:
                outtakeMotor.update(dt);
                checkReady(dt);
                break;

            case READY:
                // Continue closed-loop control to maintain flywheel speed.
                outtakeMotor.update(dt);
                checkVelocity();
                break;
        }

        updateContinuousFiring(dt);
    }

    private void checkReady(double dt) {
        double velocityError = Math.abs(targetRPM - getCurrentRPM());

        if (velocityError <= READY_TOLERANCE_RPM) {
            readyTimer += dt;
            if (readyTimer >= READY_STABLE_TIME) {
                currentState = ShooterState.READY;
            }
        } else {
            readyTimer = 0.0;
        }
    }

    private void checkVelocity() {
        double velocityError = Math.abs(targetRPM - getCurrentRPM());

        if (velocityError > READY_TOLERANCE_RPM) {
            currentState = ShooterState.SPIN_UP;
            readyTimer = 0.0;
        }
    }

    // --------------------------------------------------
    // GETTERS
    // --------------------------------------------------

    public double getCurrentRPM() {
        return ticksPerSecondToRPM(outtakeMotor.getCurrentVelocity());
    }

    public double getTargetRPM() {
        return targetRPM;
    }

    public double getReferenceRPM() {
        return ticksPerSecondToRPM(outtakeMotor.getReferenceVelocity());
    }

    /** Returns acceleration in RPM per second. */
    public double getReferenceAccelerationRPMPerSecond() {
        return ticksPerSecondToRPM(outtakeMotor.getReferenceAcceleration());
    }

    public double getMotorPower() {
        return outtakeMotor.getPower();
    }

    public boolean isReady() {
        return currentState == ShooterState.READY;
    }

    public String getState() {
        return currentState.name();
    }

    public static double getTicksPerRevolution() {
        return TICKS_PER_REV;
    }

    public static double getReadyToleranceRPM() {
        return READY_TOLERANCE_RPM;
    }

    public static double getReadyStableTimeSeconds() {
        return READY_STABLE_TIME;
    }

    public double getVoltageCompensation() {
        return outtakeMotor.getVoltageCompensation();
    }
}
