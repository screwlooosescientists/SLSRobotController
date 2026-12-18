# Tuning

## Flywheel optimizer

The **Flywheel Controller Optimizer** is an Autonomous OpMode in the `Tuning` group. It requires the hardware name `Shooter` and does not actuate the firing servo.

Before starting:

- Remove balls from the feeder.
- Clear people and objects from the flywheel.
- Set `MAX_ALLOWED_RPM` above `2600` and below the validated mechanical ceiling.
- Keep the test area clear for at least the full trial sequence.

## Trial sequence

1. Baseline trials with the current tuning
2. Acceleration-profile starting point
3. Coordinate-descent optimization
4. Final validation

The OpMode creates CSV logs on the Robot Controller and reports the best values on telemetry.

## Pedro tuners

The `pedro` package also contains FTC tuning procedures for:

- Mecanum drivetrain
- Pinpoint localization
- OTOS/three-wheel/two-wheel localizers
- OctoQuad localization
- Foresight translational and heading control
- Drivetrain/path tests

Use these on a cleared field with the appropriate pod and motor configuration. Re-tuning changes `Constants.java`, so review every generated value before reuse.
