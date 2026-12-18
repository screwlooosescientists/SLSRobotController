# Shooter

## Default behavior

The shooter flywheel defaults to:

- Target: `2600 RPM`
- Maximum motor power: `1.0`
- Encoder conversion: `28 ticks/revolution`
- READY tolerance: `50 RPM`
- READY stable time: `0.2 seconds`

The motor is reversed in `Shooter.applyControllerConfiguration`.

## State machine

| State | Behavior |
| --- | --- |
| `IDLE` | Motor stopped |
| `SPIN_UP` | Controller tracks target and waits for velocity stability |
| `READY` | Target remains within tolerance for the stable time |

Velocity entering or leaving the READY tolerance moves the shooter back to `SPIN_UP` or `READY`.

## Controller

`DcMotorSLS` implements custom velocity PIDF:

- `kP`
- `kI`
- `kD`
- `kS` static friction feed-forward
- `kV` velocity feed-forward
- `kA` acceleration feed-forward

Default values in `Shooter`:

```text
kP = 0.00007
kI = 0.000007
kD = 0.0
kS = 0.08
kV = 0.00050
kA = 0.0
```

The direct mode uses the target velocity immediately. The profiled mode can ramp a reference velocity toward the target with a configurable maximum acceleration.
