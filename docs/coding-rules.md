# Coding rules

How code in this repo should be written. Students follow these, and reviews check against them.

## The robot code

1. **Commands v3 only.** Mechanisms implement `Mechanism`. Commands are coroutines: a loop inside a command must call `co.yield()` every pass (the compiler rejects a loop without it). Operator bindings and opmodes live in `OpModeContainer.java`. Do not add Commands v2 code (`SubsystemBase`, `RobotContainer`, command classes with `execute()`); v2 and v3 cannot be in one project.
2. **Hardware only in IO classes.** Each mechanism has an IO interface, a real implementation and a simulated one (the AdvantageKit layout). Motors and sensors are read and written only inside the IO implementations. Everything else uses the inputs those classes return.
3. **It must always run in the simulator.** `./gradlew run` has to start with no robot attached. A new mechanism comes with a simulated IO class, and `Robot.java` creates every mechanism in all three modes (real, simulated, replay).
4. **Every device says which CAN bus it is on.** The swerve devices are on the CANivore. The hopper wheel is on Systemcore CAN 1. A new device needs a free ID, the right bus, and a row in the README table.
5. **Units.** WPILib math uses meters, radians and seconds. Limelight angles are in degrees. Convert where the value enters the code, and put the unit in the name of anything that is not meters, radians or seconds (`txDegrees`, `maxSpeedDegPerSec`).
6. **Every motor has current limits, and every mechanism has a default command that stops it.** Nothing should move when no button is held unless the code says why. Every Kraken has a stator current limit. Any motor that is not a swerve drive motor is limited to 60 A stator and 80 A supply or less, unless a code comment says why. A motor that runs only briefly during a match may go up to 80 A stator.
7. **Inputs are logged every loop.** Both `Telemetry.log` and AdvantageKit's `Logger` are in use here on purpose. Do not convert one into the other.
8. **Every device reports when it is disconnected or faulting, by name.** The swerve modules do this with alerts. A new mechanism does the same for each of its motors and sensors.
9. **`TunerConstants.java` holds numbers measured on the robot** (CAN IDs, the CANivore name, inversions, gear ratios, encoder offsets). A change there is checked on the robot, not just read.
10. **Never hand-edit generated or vendor files.** The files in `vendordeps/` come from the vendor: replace the whole file with the vendor's new one. The same goes for any file a tool writes during the build. (`TunerConstants.java` sits in a folder named `generated` but is maintained by hand here.)
11. **Errors.** No empty `catch` blocks. Do not catch `Exception` or `Throwable` to make an error go away. Check inputs instead of catching the crash. Catch only at the edges (files, network, vendor calls), and log what was caught.
12. **Comments say why, not what.** No commented-out code in new changes. A `TODO` says what is left and why it was left.

## Changes and pull requests

13. **When you add one thing, update the others.**
    - A new mechanism: created in all three modes in `Robot.java`, a row in the README's CAN table, an entry in `EnergyTracker` if it has motors.
    - A new button: bound in `OpModeContainer.java` and added to the README's controls table.
    - A new or updated vendor library: the README's versions table.
14. **No test settings left on.** Before a pull request is merged, switch back anything changed just for testing: a forced simulator or replay mode in `Constants.java`, tuning values typed in for one session, lowered speed limits, debug prints.
15. **One feature per pull request.** Refactors and format-only changes go in their own pull request, separate from changes to what the robot does.
16. **Say what was tested.** A pull request says whether the change ran in the simulator, on the robot, or neither. Code that has not run on the robot says so in a comment where it matters (gains, signs, directions).
17. **This repo is public.** No passwords, phone numbers or personal information in code, comments or pull requests.

## Planned, not rules yet

- Unit tests for math and unit conversions, run by the Build check.
