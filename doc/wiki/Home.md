# SLS Robot Controller Wiki

Documentation for the **BioBuzz** FTC TeamCode implementation.

## Start here

- [Getting Started](Getting-Started.md)
- [Robot Architecture](Robot-Architecture.md)
- [TeleOp Controls](TeleOp-Controls.md)
- [Hardware Configuration](Hardware-Configuration.md)
- [Autonomous](Autonomous.md)
- [Tuning](Tuning.md)
- [Troubleshooting](Troubleshooting.md)

## Project at a glance

- Android/Gradle FTC Robot Controller project
- Pedro Pathing 3.0.2 for mecanum drive and autonomous localization
- Pinpoint odometry for the robot pose
- Foresight motion control
- Custom PIDF velocity and position motor controller
- Closed-loop shooter with READY state reporting
- Yellow-ball detection through a normalized color sensor

The primary OpModes are under [`TeamCode/src/main/java/org/firstinspires/ftc/teamcode`](../../TeamCode/src/main/java/org/firstinspires/ftc/teamcode).
