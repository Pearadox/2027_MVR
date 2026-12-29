# 2027_MVR: notes for Claude

This file is read by Claude when it reviews a pull request here, when someone asks it a question with `@claude`, and when someone uses Claude on a computer with a local copy of this repo.

Keep this file short. Detail belongs in `docs/`, and this file points to it.

## What this robot is for

This is a swerve base for FRC Team 5414. It is not intended to be a competition robot. At first it is for testing programming tasks: autonomous, odometry, vision and so on. Later it may be used to test prototype mechanisms.

The code is currently set up for SDS MK5n modules (Kraken X44 steer motors, Kraken X60 drive motors). It may move to a base with SDS MK4i modules with Kraken X60s for both steer and drive.

The code runs on a Systemcore with WPILib 2027 and Commands v3. Shortly after kickoff we plan to add vision odometry, with a mix of Limelight, Luna or ThriftyCam cameras plugged directly into the Systemcore.

All swerve devices are on a CANivore. There is one more motor, not part of the swerve, on the Systemcore's own CAN bus.

The people writing code here are high school students, and we still hold the code to a high standard. Mentors and student leads approve pull requests.

## The rules

The coding rules apply to every change, whoever or whatever writes it:

@docs/coding-rules.md

Before reviewing a pull request, read `docs/reviewing.md` and follow it exactly, including its limits on length.

## Commands

```
./gradlew build     # compile and check
./gradlew run       # run in the simulator
./gradlew deploy    # send to the robot
```

## Check an API before you rely on it

WPILib 2027, Commands v3 and the 2027 vendor libraries are newer than most of what you know. Before you say how an API works, check it, in this order:

1. This repo's own code, which compiles against the real libraries.
2. The official docs for the versions we use:
   - WPILib 2027 docs: https://docs.wpilib.org/en/latest/ (use `latest`, which is 2027; `stable` is the 2026 season)
   - Commands v3: https://docs.wpilib.org/en/latest/docs/software/commandbased/commands-v3/index.html
   - What changed for 2027: https://docs.wpilib.org/en/latest/docs/yearly-overview/yearly-changelog.html
   - WPILib 2027 Java API reference: https://github.wpilib.org/allwpilib/docs/development/java/index.html
   - Phoenix 6 docs: https://v6.docs.ctr-electronics.com/en/latest/
   - Phoenix 6 Java API reference: https://api.ctr-electronics.com/phoenix6/latest/java/
   - AdvantageKit docs: https://docs.advantagekit.org/
   - Limelight NetworkTables API: https://docs.limelightvision.io/docs/docs-limelight/apis/complete-networktables-api
3. If neither settles it, say plainly that you are not sure.

Never suggest an older pattern (Commands v2, the 2026 package names) because it is the one you know.

## Working with AI in this repo

- The person at the keyboard is the author. Commits use that person's own git name and email, never a bot or AI identity.
- No AI credit in commits or pull requests: no co-author lines and no "generated with" lines.
- Do not push, open a pull request or merge unless a person asks.
- If the docs here are wrong about the code, fix the doc in the same pull request.
