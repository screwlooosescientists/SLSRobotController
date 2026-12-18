# Troubleshooting

## The robot rolls the wrong way

1. Check the FTC motor direction in `HardwareMap`.
2. Check the opposite direction declarations in `pedro/Constants`.
3. Re-run a low-speed TeleOp test.

## The shooter does not reach or hold RPM

- Verify the `Shooter` hardware name is exactly `Shooter`.
- Confirm the motor is a `DcMotorEx`.
- Reduce target RPM or increase the validated maximum speed only after a mechanical check.
- Re-run the Flywheel Controller Optimizer.
- Check that `Shooter.Update(dt)` is called every loop.

## READY never appears

READY requires:

- Error at or below `50 RPM`
- Stable for at least `0.20 seconds`
- A normal loop delta between `0` and `0.5 seconds`

If loop update gaps exceed `0.5 seconds`, the shooter update is intentionally skipped.

## Ball detection is unreliable

- Verify the `ballDetector` hardware name.
- Check color sensor mounting and lighting.
- Confirm the target yellow is within HSV hue `60-120`.
- Verify saturation remains at least `0.35`.
- Use the HSV getter for live debugging.

## Autonomous follows the wrong route

- Confirm the correct Red/Blue OpMode is selected.
- Verify the starting pose is set with the robot in the actual starting location.
- Check alliance-side coordinate conventions.
- Re-check Pinpoint pod offset and direction values.
- Test localization by reading x, y, and heading telemetry before attempting a full route.
