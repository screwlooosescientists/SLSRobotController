## TeamCode Module

The robot code is organized around one FTC TeleOp entry point, a central robot
coordinator, and focused mechanisms:

Repository-specific documentation is available in the
[SLS Robot Controller wiki](../../../../../../../../doc/wiki/Home.md).

```mermaid
flowchart TD
    DS["FTC Driver Station / SDK"] --> TeleOp["MainTeleop<br/>TeleOp entry point"]
    TeleOp --> Robot["Robot<br/>initializes and coordinates mechanisms"]
    Robot --> Hardware["HardwareMap<br/>binds configured robot devices"]
    Robot --> Drive["Drive"]
    Robot --> Intake["Intake"]
    Robot --> Shooter["Shooter"]
    Hardware --> Drive
    Hardware --> Intake
    Hardware --> Shooter
    Pathing["Pedro Pathing constants"] -. "motion configuration" .-> Drive
```
