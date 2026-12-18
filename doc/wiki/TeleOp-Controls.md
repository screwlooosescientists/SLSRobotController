# TeleOp Controls

Main TeleOp uses Gamepad 1 for drivetrain and Gamepad 2 for mechanisms.

## Gamepad 1 - drive

| Input | Action |
| --- | --- |
| Left stick Y | Forward/reverse |
| Left stick X | Left/right strafe |
| Right stick X | Turn |

`Drive` uses Pedro field-centric manual control. The follower's current heading determines which direction is "forward."

## Gamepad 2 - shooter

| Input | Action |
| --- | --- |
| Left trigger > 0.5 | Spin flywheel up to 2600 RPM |
| Left bumper | Stop flywheel |
| Triangle | Fire position: servo `0.25` |
| Release Triangle | Firing servo rest position: `0.10` |
| Circle | Flower/scouper servo position `1.0` |
| Release Circle | Flower/scouper servo position `0.0` |

## Gamepad 2 - intake

| Input | Action |
| --- | --- |
| Right trigger > 0.5 | Run intake |
| Right bumper | Stop intake |

The intake motor receives negative `-maxSpeed`. Its default maximum speed is `-1.0` internally and is clamped in `setMaxSpeed`.
