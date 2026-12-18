# Getting Started

## Layout

Open this repository in Android Studio and use the FTC SDK project structure. The build includes two Android modules:

- `FtcRobotController` - FTC SDK/controller application
- `TeamCode` - team OpModes and robot code

## Build and deploy

1. Connect the robot controller device.
2. Open the project in Android Studio.
3. Sync Gradle.
4. Build and deploy the `TeamCode` module.
5. Use the Driver Station to select an OpMode.

The FTC SDK dependencies and Pedro Pathing libraries are declared in `build.dependencies.gradle`.

## First TeleOp run

Before driving:

1. Configure the hardware names listed in [Hardware Configuration](Hardware-Configuration.md).
2. Verify the four mecanum motor directions.
3. Verify the Pinpoint device name and pod directions.
4. Select **Teleop** from the **BioBuzz** group.
5. Press the Init button, then confirm telemetry initializes.
6. Press Start and test drive controls at low speed.

## Repository layout

| Path | Purpose |
| --- | --- |
| `TeamCode/.../teamcode` | Team OpModes and robot classes |
| `TeamCode/.../teamcode/Auto` | Four alliance and route autonomous OpModes |
| `TeamCode/.../teamcode/pedro` | Pedro/Pinpoint constants and tuning procedures |
| `TeamCode/.../teamcode/Tuning` | Flywheel controller optimization |
| `TeamCode/.../teamcode/Data` | Hardware and input abstractions |
| `TeamCode/.../teamcode/SLS_Classes` | Custom motor wrapper |
