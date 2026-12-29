// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import static org.wpilib.units.Units.Nanoseconds;
import static org.wpilib.units.Units.Seconds;

import first.robot.commands.DriveCommands;
import first.robot.generated.TunerConstants;
import first.robot.subsystems.drive.Drive;
import first.robot.subsystems.drive.GyroIO;
import first.robot.subsystems.drive.GyroIOPigeon2;
import first.robot.subsystems.drive.ModuleIO;
import first.robot.subsystems.drive.ModuleIOSim;
import first.robot.subsystems.drive.ModuleIOTalonFX;
import first.robot.subsystems.hopper.Hopper;
import first.robot.subsystems.hopper.HopperIO;
import first.robot.subsystems.hopper.HopperIOReal;
import first.robot.subsystems.hopper.HopperIOSim;
import first.robot.subsystems.vision.Vision;
import first.robot.subsystems.vision.VisionConstants;
import first.robot.subsystems.vision.VisionIO;
import first.robot.subsystems.vision.VisionIOLimelight;
import first.robot.util.PhoenixUtil;
import java.util.ArrayList;
import org.littletonrobotics.junction.LoggedOpModeRobot;
import org.littletonrobotics.junction.Logger;
import org.littletonrobotics.junction.networktables.NT4Publisher;
import org.wpilib.command3.Command;
import org.wpilib.command3.Scheduler;
import org.wpilib.command3.SchedulerEvent;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.hardware.hal.RobotMode;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;
import org.wpilib.system.RobotController;
import org.wpilib.telemetry.Telemetry;

public class Robot extends LoggedOpModeRobot {
  private final long startTimestamp = RobotController.getMonotonicTime();

  public final CommandXboxController driver = new CommandXboxController(0);

  public final Drive drive;

  public final Vision vision;

  public final Hopper hopper;

  public final DriveCommands driveCommands;

  private final ArrayList<String> issues = new ArrayList<String>();

  public Robot() {

    switch (Constants.currentMode) {
      case REAL:
        // Real robot, instantiate hardware IO implementations
        drive =
            new Drive(
                new GyroIOPigeon2(),
                new ModuleIOTalonFX(TunerConstants.FrontLeft),
                new ModuleIOTalonFX(TunerConstants.FrontRight),
                new ModuleIOTalonFX(TunerConstants.BackLeft),
                new ModuleIOTalonFX(TunerConstants.BackRight));
        vision =
            new Vision(
                Robot::dropVisionMeasurement,
                new VisionIOLimelight(VisionConstants.camera0Name, drive::getRotation));
        hopper = new Hopper(new HopperIOReal());
        break;
      case SIM:
        // Sim robot, instantiate physics sim IO implementations

        drive =
            new Drive(
                new GyroIO() {},
                new ModuleIOSim(TunerConstants.FrontLeft),
                new ModuleIOSim(TunerConstants.FrontRight),
                new ModuleIOSim(TunerConstants.BackLeft),
                new ModuleIOSim(TunerConstants.BackRight));
        vision = new Vision(Robot::dropVisionMeasurement, new VisionIO() {});
        hopper = new Hopper(new HopperIOSim());
        break;
      default:
        // Replayed robot, disable IO implementations
        drive =
            new Drive(
                new GyroIO() {},
                new ModuleIO() {},
                new ModuleIO() {},
                new ModuleIO() {},
                new ModuleIO() {});
        vision = new Vision(Robot::dropVisionMeasurement, new VisionIO() {});
        hopper = new Hopper(new HopperIO() {});
        break;
    }

    driveCommands = new DriveCommands(drive);

    Scheduler.getDefault()
        .addPeriodic(() -> {
          PhoenixUtil.refreshAll();
          drive.periodic();
          vision.periodic();
          hopper.logIO();
        });

    addAuto(Command.noRequirements(co -> {}).named("auto1"));
    addAuto(Command.noRequirements(co -> {}).named("auto2"));
    addAuto(Command.noRequirements(co -> {}).named("auto3"));

    publishOpModes();

    Logger.addDataReceiver(new NT4Publisher());
    Logger.start();
  }

  @Override
  public void robotPeriodic() {
    Command[] runningCommands =
        Scheduler.getDefault().getRunningCommands().toArray(new Command[] {});
    String[] names = new String[runningCommands.length];
    for (int i = 0; i < names.length; i++) {
      names[i] = runningCommands[i].name();
    }
    Telemetry.log("Commands/Running", names);

    Scheduler.getDefault()
        .addEventListener(event -> {
          String message;
          // Alert alert;
          switch (event) {
            case SchedulerEvent.Interrupted(Command cmd, Command other, long time_ns):
              // alert = new Alert(Seconds.convertFrom(time_ns, Nanoseconds) + "", other.name() + "
              // interrupted by " + cmd.name(), Level.LOW);
              message =
                  Seconds.convertFrom(time_ns - startTimestamp, Nanoseconds)
                      + ": "
                      + cmd.name()
                      + " interrupted by "
                      + other.name();
              if (!issues.contains(message)) issues.addFirst(message);
              break;
            case SchedulerEvent.CompletedWithError(Command cmd, Error e, long time_ns):
              // alert = new Alert(Seconds.convertFrom(time_ns, Nanoseconds) + "", cmd.name() + "
              // completed with error " + e.getLocalizedMessage(), Level.LOW);
              message =
                  Seconds.convertFrom(time_ns - startTimestamp, Nanoseconds)
                      + ": "
                      + cmd.name()
                      + "completed with error "
                      + e.getMessage();
              if (!issues.contains(message)) issues.addFirst(message);
              break;
            // case SchedulerEvent.Canceled(Command cmd, long time_ns):
            //   // alert = new Alert(Seconds.convertFrom(time_ns, Nanoseconds) + "", cmd.name() + "
            // canceled ", Level.LOW);
            //   message = Seconds.convertFrom(time_ns, Nanoseconds)/100 + ": " + cmd.name() + "
            // cancelled";
            //   if(!issues.contains(message)) issues.addFirst(message);
            //   break;
            default:
              // alert = null;
              break;
          }
          // if (alert != null) alert.set(true);
        });
    Telemetry.log("Commands/Issues", issues.toArray(new String[] {}));

    Scheduler.getDefault().run();
  }

  @Override
  public void simulationStart() {}

  @Override
  public void simulationPeriodic() {}

  @Override
  public void disabledStart() {}

  @Override
  public void disabledPeriodic() {}

  @Override
  public void disabledEnd() {}

  @Override
  public void nonePeriodic() {}

  // TODO(2027 beta field origin): vision poses are dropped here because the Limelight poses are
  // still blue corner poses while this beta puts the field origin at the field center; pass
  // drive::addVisionMeasurement to Vision again once the poses are converted to the new origin.
  private static void dropVisionMeasurement(
      Pose2d visionRobotPoseMeters,
      double timestampSeconds,
      Matrix<N3, N1> visionMeasurementStdDevs) {}

  private void addAuto(Command autoCommand) {
    addOpMode(
        RobotMode.AUTONOMOUS, autoCommand.name(), () -> OpModeContainer.generateAuto(autoCommand));
  }
}
