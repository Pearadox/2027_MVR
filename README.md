# 2027_MVR

Team 5414's 2027 swerve base: the 2026 competition chassis with the top mechanisms taken off, running on a Systemcore controller.

## What is in here

- **Swerve drive**: 4 Kraken X60 drive motors, 4 Kraken X44 steer motors, 4 CANcoders and a Pigeon 2.
- **Limelight vision**: the camera named `limelight-lemon` is read and logged. Its position estimates are not used for odometry yet (see Known gaps).
- **Hopper wheel**: one Kraken X60.

## Versions

| Piece | Version |
|---|---|
| WPILib | 2027.1-1.0-beta (Java 25, Commands v3, opmodes) |
| Phoenix 6 | 27.0.0-beta-1 (devices need 27.x firmware) |
| AdvantageKit | 27.0.0-beta-1 |

These are pre-release versions. When a vendor publishes a newer one, update the file in `vendordeps/` and the plugin version at the top of `build.gradle` in one pull request.

## CAN layout

| Bus | Device | ID |
|---|---|---|
| CANivore, named `Default Name` | Drive motors (front left, front right, back left, back right) | 1, 2, 3, 4 |
| CANivore | Steer motors (same order) | 5, 6, 7, 8 |
| CANivore | CANcoders (same order) | 11, 12, 13, 14 |
| CANivore | Pigeon 2 | 15 |
| Systemcore CAN 1 | Hopper wheel motor | 42 |

The CANivore name is set in `TunerConstants.java` and must match the name Phoenix Tuner X shows. The hopper bus and ID are in `HopperConstants.java`.

## Driver controls (Xbox controller, port 0)

| Control | Action |
|---|---|
| Left stick | Drive |
| Right stick | Turn |
| Menu button | Reset heading |
| Right bumper (hold) | Hopper wheel forward |
| Left bumper (hold) | Hopper wheel reverse |

## Build, simulate, deploy

You need WPILib 2027.1-1.0-beta installed, or just a Java 25 JDK for building.

```
./gradlew build     # compile and check
./gradlew run       # run in the simulator on your computer
./gradlew deploy    # send to the robot
```

In WPILib VS Code these are "Build Robot Code", "Simulate Robot Code" and "Deploy Robot Code".

Your code is formatted automatically every time you build. The Build check on a pull request fails if a file is not formatted. To fix that, run `./gradlew spotlessApply` (or just build) and commit the result.

## Known gaps

- **Field origin**: WPILib 2027 measures the field from its center, and the Limelight still reports positions from the blue corner. Until that is sorted out, vision positions are logged and dropped. Search the code for `TODO(2027 beta field origin)`.
- **Autonomous**: the three autos are empty placeholders. There is no PathPlanner release for this WPILib beta yet.
- **Tag layout**: the AprilTag layout is still the 2026 field.

## Pull requests

`main` is protected. To change it:

1. Make a branch in this repo (not in your own fork).
2. Open a pull request. Open it as a **draft** while you are still working.
3. The **Build** check must pass, and one other person must approve.

### Claude code review

When you open a pull request, Claude (an AI) reads your changes and leaves comments, usually within a few minutes.

- Claude waits until a draft is marked "Ready for review".
- It reviews **once**. If you push more changes and want another look, comment `@claude review`.
- You can ask it questions in a PR comment, like `@claude why does this command never finish?`
- It gives advice, not a grade. It can be wrong, especially about new 2027 WPILib features like Commands v3. If a comment does not make sense, ask a lead or a mentor.
- Claude cannot review pull requests from forks.
- This repo is public, so your code, your PR and Claude's comments are public too. Never put passwords, phone numbers or personal information in code or in a PR.
