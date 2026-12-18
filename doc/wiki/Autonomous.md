# Autonomous

## Registered routes

| OpMode | Group | Start pose | Route shape |
| --- | --- | --- | --- |
| `Red 1` | Autonomous | `(86.5196, 132.298, 90 deg)` | Shoot, flower curve, path 3, path 4 |
| `Blue 1` | Autonomous | `(86.5196, 132.298, 90 deg)` | Shoot, flower curve, path 3, path 4 |
| `Red 2` | Autonomous | `(78.6807, 8.8193, -90 deg)` | Four linked point/curve routes |
| `Blue 2` | Autonomous | `(78.6807, 8.8193, -90 deg)` | Four linked point/curve routes |

All autonomous routines use Pedro `Follower`, `PoseFactory.degrees()`, `Scheduler`, and sequential `follow` commands.

## Execution loop

Each route:

1. Creates the configured follower.
2. Sets and updates the starting pose.
3. Waits for START.
4. Schedules its sequential path command.
5. Updates the follower and Ivy scheduler each loop.
6. Displays pose and remaining path data.

## Route conventions

- Poses use `(x, y, heading)` with heading in degrees.
- Curves use control poses where additional shaping is needed.
- `.constant(...)` requests a held endpoint heading.
- `.linear(...)` and `.tangent()` control heading behavior across a path.

Before changing routes, verify the coordinate system and alliance-side conventions in `Constants` and in the selected route. Re-measure the starting pose whenever the robot is reset or its pod setup changes.
