# Robot Architecture

## Runtime flow

```mermaid
flowchart TD
    DS[FTC Driver Station] --> TeleOp[MainTeleop]
    TeleOp --> Robot[Robot]
    Robot --> Input[InputController]
    Robot --> Drive[Drive]
    Robot --> Intake[Intake]
    Robot --> Shooter[Shooter]
    Robot --> Hardware[Static HardwareMap]
    Hardware --> DriveDevices[Drivetrain motors]
    Hardware --> Mechanisms[Shooter, intake, sensors, servos]
    Drive --> Pedro[Pedro Follower]
    Pedro --> Pinpoint[Pinpoint localizer]
    Pedro --> Mecanum[Mecanum drivetrain]
    Pedro --> Foresight[Foresight controller]
```

## MainTeleop

`MainTeleop` is the only production TeleOp entry point. It:

1. Creates a `Robot` with both gamepads.
2. Initializes hardware and subsystems.
3. Waits for START.
4. Calls `Robot.Update()` every loop.
5. Publishes shooter and ball-state telemetry.

## Robot coordinator

`Robot.Initialize` is the initialization boundary:

- Initializes static hardware bindings.
- Constructs `Drive`, `Shooter`, and `Intake`.
- Starts the update timer and initializes the drive follower.

`Robot.Update` converts controller input to subsystem commands and calculates loop delta time.

## Subsystems

### Drive

`Drive` creates a Pedro `Follower` and performs field-centric manual control with `ManualDrive.fieldCentric`. The command uses the follower heading for field orientation.

### Shooter

`Shooter` owns flywheel speed state, PIDF/acceleration profiling, and firing-servo commands. It reports `IDLE`, `SPIN_UP`, or `READY`.

### Intake

`Intake` owns the intake motor and flower/scouper servo state machine. It also checks whether the color sensor reports a yellow ball.

### Data classes

- `HardwareMap` maps names to SDK hardware objects.
- `InputController` reads gamepad state and produces `InputState`.
- `InputState` is the normalized subsystem command object.
