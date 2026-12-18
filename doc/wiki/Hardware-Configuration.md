# Hardware Configuration

Configure these names in the Robot Controller app exactly as written.

| Configuration name | FTC type | Purpose |
| --- | --- | --- |
| `left_front` | `DcMotor` | Front-left mecanum motor |
| `right_front` | `DcMotor` | Front-right mecanum motor |
| `left_back` | `DcMotor` | Rear-left mecanum motor |
| `right_back` | `DcMotor` | Rear-right mecanum motor |
| `Shooter` | `DcMotorEx` | Flywheel motor |
| `fire_Shooter` | `Servo` | Ball firing servo |
| `IntakeMotor` | `DcMotor` | Intake roller |
| `ballDetector` | `NormalizedColorSensor` | Yellow-ball detection |
| `flouwerServo` | `Servo` | Flower/scouper servo |
| `pinpoint` | GoBILDA Pinpoint | Pedro odometry localizer |

## Motor directions

The static FTC hardware map reverses:

- `right_front`
- `right_back`
- `left_back`

Pedro `Constants` configures the mecanum directions independently:

- Front left: **reverse**
- Front right: **reverse**
- Back left: **forward**
- Back right: **reverse**

If the robot rolls opposite the requested direction, verify the motor direction in both configuration and `Constants` rather than changing only one location.

## Pinpoint

Pedro currently uses:

- GoBILDA 4-bar pods
- X pod offset: `0.35235048279048886` inches
- Y pod offset: `-3.3235754178264947` inches
- X pod direction: forward
- Y pod direction: forward
- Distance unit: inches

Re-tune these values if the pod mounting or localizer wiring changes.

## Ball detector

The intake converts the normalized RGB reading to HSV. A ball is considered owned when:

- Hue: `60` through `120`
- Saturation: at least `0.35`
- Value: at least `0`
