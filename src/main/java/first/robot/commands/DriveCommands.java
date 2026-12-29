// Copyright (c) 2021-2026 Littleton Robotics
// http://github.com/Mechanical-Advantage
//
// Use of this source code is governed by a BSD
// license that can be found in the LICENSE file
// at the root directory of this project.

package first.robot.commands;

import org.wpilib.math.util.MathUtil;
import org.wpilib.math.controller.ProfiledPIDController;
import org.wpilib.math.filter.SlewRateLimiter;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Transform2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.math.trajectory.TrapezoidProfile;
import org.wpilib.math.util.UnitConversions;
import org.wpilib.driverstation.MatchState;
import org.wpilib.driverstation.Alliance;
import org.wpilib.system.Timer;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.tunable.Tunable;
import org.wpilib.tunable.TunableConfig;
import org.wpilib.tunable.TunableDouble;
import org.wpilib.tunable.TunableOption;
import org.wpilib.tunable.Tunables;
import org.littletonrobotics.junction.Logger;
import org.wpilib.command3.Command;

import first.robot.subsystems.drive.Drive;
import first.robot.subsystems.drive.DriveConstants;

import static org.wpilib.units.Units.Seconds;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

public class DriveCommands {

    private final Drive drive;

    private static final double DEADBAND = 0.1;

    // private final LoggedTunableNumber anglekP = new LoggedTunableNumber("Align/Angle/kP", 7.0);
    // private final LoggedTunableNumber anglekD = new LoggedTunableNumber("Align/Angle/kD", 0.4);
    // private final LoggedTunableNumber angleMaxVel = new LoggedTunableNumber("Align/Angle/Max Velocity Deg", 360.0);
    // private final LoggedTunableNumber angleMaxAccel = new LoggedTunableNumber("Align/Angle/Max Acceleration Deg", 720.0);
    private final TunableDouble anglekP = TunableDouble.create(7.0);
    private final TunableDouble anglekD = TunableDouble.create(0.4);
    private final TunableDouble angleMaxVel = TunableDouble.create(360); // deg/s
    private final TunableDouble angleMaxAccel = TunableDouble.create(720); // deg/s/s

    // Facing an AprilTag by Limelight tx; conservative start values, not yet checked on the robot
    private final TunableDouble tagkP = TunableDouble.create(2.0);
    private final TunableDouble tagkD = TunableDouble.create(0.0);
    private final TunableDouble tagMaxVel = TunableDouble.create(180); // deg/s
    private final TunableDouble tagMaxAccel = TunableDouble.create(360); // deg/s/s
    
    // private final LoggedTunableNumber drivekP = new LoggedTunableNumber("Align/Drive/kP", 7.0);
    // private final LoggedTunableNumber drivekD = new LoggedTunableNumber("Align/Drive/kD", 0.4);
    // private final LoggedTunableNumber driveMaxVel = new LoggedTunableNumber("Align/Drive/Max Velocity m/s", 4.0);
    // private final LoggedTunableNumber driveMaxAccel = new LoggedTunableNumber("Align/Drive/Max Acceleration m/s/s", 10.0);
    private final TunableDouble drivekP = TunableDouble.create(7.0);
    private final TunableDouble drivekD = TunableDouble.create(0.4);
    private final TunableDouble driveMaxVel = TunableDouble.create(4.0); // m/s
    private final TunableDouble driveMaxAccel = TunableDouble.create(10.0); // m/s/s

    private static final double FF_START_DELAY = 2.0; // Secs
    private static final double FF_RAMP_RATE = 0.1; // Volts/Sec
    private static final double WHEEL_RADIUS_MAX_VELOCITY = 0.25; // Rad/Sec
    private static final double WHEEL_RADIUS_RAMP_RATE = 0.05; // Rad/Sec^2

    public DriveCommands(Drive drive) {
        this.drive = drive;

        Tunables.publish("Align/Angle/kP", anglekP);
        Tunables.publish("Align/Angle/kD", anglekD);
        Tunables.publish("Align/Angle/Max Velocity dps", angleMaxVel);
        Tunables.publish("Align/Angle/Max Acceleration dps^2", angleMaxAccel);

        Tunables.publish("Align/Tag/kP", tagkP);
        Tunables.publish("Align/Tag/kD", tagkD);
        Tunables.publish("Align/Tag/Max Velocity dps", tagMaxVel);
        Tunables.publish("Align/Tag/Max Acceleration dps^2", tagMaxAccel);

        Tunables.publish("Align/Drive/kP", drivekP);
        Tunables.publish("Align/Drive/kD", drivekD);
        Tunables.publish("Align/Drive/Max Velocity mps", driveMaxVel);
        Tunables.publish("Align/Drive/Max Acceleration mps^2", driveMaxAccel);
    }

    private static Translation2d getLinearVelocityFromJoysticks(double x, double y) {
        // Apply deadband
        double linearMagnitude = MathUtil.applyDeadband(Math.hypot(x, y), DEADBAND);
        Rotation2d linearDirection = new Rotation2d(Math.atan2(y, x));

        // Square magnitude for more precise control
        linearMagnitude = linearMagnitude * linearMagnitude;

        // Return new linear velocity
        return new Pose2d(Translation2d.ZERO, linearDirection)
        .transformBy(new Transform2d(linearMagnitude, 0.0, Rotation2d.ZERO))
        .getTranslation();
    }

    public void setDriveDefaultCommand(Command cmd) {
        drive.setDefaultCommand(cmd);
    }

    /**
     * Field relative drive command using two joysticks (controlling linear and angular velocities).
     */
    public Command joystickDrive(
                DoubleSupplier xSupplier,
                DoubleSupplier ySupplier,
                DoubleSupplier omegaSupplier) {
        return drive.run(co -> {
            while(true) {
                // Get linear velocity
                Translation2d linearVelocity =
                getLinearVelocityFromJoysticks(xSupplier.getAsDouble(), ySupplier.getAsDouble());

                // Apply rotation deadband
                double omega = MathUtil.applyDeadband(omegaSupplier.getAsDouble(), DEADBAND);

                // Square rotation value for more precise control
                omega = Math.copySign(omega * omega, omega);
                // Convert to field relative speeds & send command
                ChassisVelocities velocities =
                    new ChassisVelocities(
                        linearVelocity.getX() * drive.getMaxLinearSpeedMetersPerSec(),
                        linearVelocity.getY() * drive.getMaxLinearSpeedMetersPerSec(),
                        omega * drive.getMaxAngularSpeedRadPerSec());
                boolean isFlipped =
                    MatchState.getAlliance().isPresent()
                    && MatchState.getAlliance().get() == Alliance.RED;
                drive.runVelocity(
                    velocities.toRobotRelative(
                        isFlipped
                        ? drive.getRotation().plus(new Rotation2d(Math.PI))
                        : drive.getRotation()
                    )
                );
                co.yield();
            }
        }).named("JOYSTICK DRIVE");
    }

    /**
     * Field relative drive command using joystick for linear control and PID for angular control.
     * Possible use cases include snapping to an angle, aiming at a vision target, or controlling
     * absolute rotation with a joystick.
     */
    public Command joystickDriveAtAngle(
                DoubleSupplier xSupplier,
                DoubleSupplier ySupplier,
                Supplier<Rotation2d> rotationSupplier) {

        // Construct command
        return drive.run(co -> {
            // Create PID controller
            ProfiledPIDController angleController =
                new ProfiledPIDController(
                    anglekP.get(),
                    0.0,
                    anglekD.get(),
                    new TrapezoidProfile.Constraints(UnitConversions.degreesToRadians(angleMaxVel.get()), UnitConversions.degreesToRadians(angleMaxAccel.get())));
            angleController.enableContinuousInput(-Math.PI, Math.PI);

            // Reset PID controller when command starts
            angleController.reset(drive.getRotation().getRadians());
            while(true) {

                // Get linear velocity
                Translation2d linearVelocity =
                    getLinearVelocityFromJoysticks(xSupplier.getAsDouble(), ySupplier.getAsDouble());

                // Calculate angular speed
                double omega =
                    angleController.calculate(
                    drive.getRotation().getRadians(), rotationSupplier.get().getRadians());

                // Convert to field relative speeds & send command
                ChassisVelocities velocities =
                    new ChassisVelocities(
                        linearVelocity.getX() * drive.getMaxLinearSpeedMetersPerSec(),
                        linearVelocity.getY() * drive.getMaxLinearSpeedMetersPerSec(),
                        omega);
                boolean isFlipped =
                    MatchState.getAlliance().isPresent()
                    && MatchState.getAlliance().get() == Alliance.RED;
                drive.runVelocity(
                    velocities.toRobotRelative(
                        isFlipped
                        ? drive.getRotation().plus(new Rotation2d(Math.PI))
                        : drive.getRotation()
                    )
                );
                co.yield();
            }
        }).named("JOYSTICK DRIVE AT ANGLE " + Math.round(rotationSupplier.get().getDegrees() * 100.0) / 100.0 + "°");
    }

    /**
     * Field relative drive command using joystick for linear control and, while a tag is visible,
     * PID on the camera's horizontal offset so the robot's front faces the tag. With no tag visible,
     * rotation comes from the omega joystick as in joystickDrive.
     */
    public Command joystickDriveFacingTag(
                DoubleSupplier xSupplier,
                DoubleSupplier ySupplier,
                DoubleSupplier omegaSupplier,
                BooleanSupplier hasTargetSupplier,
                Supplier<Rotation2d> targetXSupplier) {

        // Construct command
        return drive.run(co -> {
            // Create PID controller
            ProfiledPIDController tagController =
                new ProfiledPIDController(
                    tagkP.get(),
                    0.0,
                    tagkD.get(),
                    new TrapezoidProfile.Constraints(UnitConversions.degreesToRadians(tagMaxVel.get()), UnitConversions.degreesToRadians(tagMaxAccel.get())));
            tagController.enableContinuousInput(-Math.PI, Math.PI);

            // Reset PID controller when command starts
            tagController.reset(targetXSupplier.get().getRadians());
            boolean wasTracking = false;
            while(true) {

                // Get linear velocity
                Translation2d linearVelocity =
                    getLinearVelocityFromJoysticks(xSupplier.getAsDouble(), ySupplier.getAsDouble());

                boolean tracking = hasTargetSupplier.getAsBoolean();
                double txRadians = targetXSupplier.get().getRadians();
                double omega;
                if (tracking) {
                    // Restart the profile from the current offset whenever a tag is (re)acquired
                    if (!wasTracking) {
                        tagController.reset(txRadians);
                    }
                    // Limelight tx is positive with the tag to the RIGHT and omega is positive turning LEFT, so driving tx to 0 gives a negative (clockwise) omega for a positive tx.
                    // The sign and gains have not been checked on the robot.
                    omega = tagController.calculate(txRadians, 0.0);
                } else {
                    // No tag: rotation from the joystick exactly as in joystickDrive
                    omega = MathUtil.applyDeadband(omegaSupplier.getAsDouble(), DEADBAND);
                    omega = Math.copySign(omega * omega, omega);
                    omega = omega * drive.getMaxAngularSpeedRadPerSec();
                }
                wasTracking = tracking;

                Logger.recordOutput("Align/FacingTag/Tracking", tracking);
                Logger.recordOutput("Align/FacingTag/TxErrorDeg", tracking ? Math.toDegrees(txRadians) : 0.0);
                Logger.recordOutput("Align/FacingTag/Omega", omega);

                // Convert to field relative speeds & send command
                ChassisVelocities velocities =
                    new ChassisVelocities(
                        linearVelocity.getX() * drive.getMaxLinearSpeedMetersPerSec(),
                        linearVelocity.getY() * drive.getMaxLinearSpeedMetersPerSec(),
                        omega);
                boolean isFlipped =
                    MatchState.getAlliance().isPresent()
                    && MatchState.getAlliance().get() == Alliance.RED;
                drive.runVelocity(
                    velocities.toRobotRelative(
                        isFlipped
                        ? drive.getRotation().plus(new Rotation2d(Math.PI))
                        : drive.getRotation()
                    )
                );
                co.yield();
            }
        }).named("JOYSTICK DRIVE FACING TAG");
    }

    public Command goToPose(Supplier<Pose2d> pose) {
        return drive.run(co -> {

            Pose2d goal = pose.get();

            Telemetry.log("Align/Trajectory", new Translation2d[] {drive.getPose().getTranslation(), goal.getTranslation()});

            // Create PID controller
            ProfiledPIDController angleController =
                new ProfiledPIDController(
                    anglekP.get(),
                    0.0,
                    anglekD.get(),
                    new TrapezoidProfile.Constraints(UnitConversions.degreesToRadians(angleMaxVel.get()), UnitConversions.degreesToRadians(angleMaxAccel.get())));
            angleController.enableContinuousInput(-Math.PI, Math.PI);
            angleController.setGoal(goal.getRotation().getRadians());
            angleController.setTolerance(UnitConversions.degreesToRadians(1.));

            // Reset PID controller when command starts
            angleController.reset(drive.getRotation().getRadians());

            ProfiledPIDController driveController =
                new ProfiledPIDController(
                    drivekP.get(),
                    0.0,
                    drivekD.get(),
                    new TrapezoidProfile.Constraints(driveMaxVel.get(), driveMaxAccel.get()));
            
            Translation2d error = goal.minus(drive.getPose()).getTranslation();
            Rotation2d direction = error.getAngle().orElse(drive.getRotation());

            ChassisVelocities currentVelocity = drive.getChassisVelocities();
            double velocityTowardsTarget = (currentVelocity.vx * direction.getCos()) + (currentVelocity.vy * direction.getSin());
            
            driveController.reset(error.getNorm(), velocityTowardsTarget); // "current position"
            // we set the position this way because the goal (pose) is thus (0, 0): that way, the drive pose IS the error
            driveController.setGoal(0);
            driveController.setTolerance(UnitConversions.inchesToMeters(1));

            while(!driveController.atGoal() || !angleController.atGoal()) {

                error = goal.minus(drive.getPose()).getTranslation();
                direction = error.getAngle().orElse(drive.getRotation().minus(Rotation2d.PI)).plus(Rotation2d.PI);
                // flipped because the direction of the error vector is opposite the direction of the necessary robot velocity vector

                double twist = 
                    angleController.calculate(drive.getRotation().getRadians());
                
                double velocity = 
                    driveController.calculate(
                        error.getNorm());
                
                Translation2d throttle = new Translation2d(
                    velocity,
                    direction);

                drive.runVelocity(new ChassisVelocities(throttle.getX(), throttle.getY(), twist));
                
                Telemetry.log("Align/Goal Pose", goal);
                Telemetry.log("Align/Translation Error", error.getNorm());
                Telemetry.log("Align/Rotation Error", goal.getRotation().minus(drive.getRotation()).getDegrees());
                Telemetry.log("Align/Throttle", velocity);
                Telemetry.log("Align/Direction", direction.getDegrees());
                Telemetry.log("Align/Twist", twist);

                co.yield();
            }

        }).named(String.format("GO TO (%.2f, %.2f) AT %.2f°", pose.get().getX(), pose.get().getY(), pose.get().getRotation().getDegrees()));
    }

    public Command driveCircle() {
        return drive.run(co -> {
            Rotation2d direction = Rotation2d.fromDegrees(1);
            Translation2d linearVelocity = new Translation2d(0.5, direction);

            while(!direction.equals(Rotation2d.ZERO)) {
                ChassisVelocities velocity = new ChassisVelocities(
                    linearVelocity.getX(),
                    linearVelocity.getY(),
                    0.0);
                
                drive.runVelocity(velocity);

                direction = direction.plus(Rotation2d.fromDegrees(0.5));
                linearVelocity = new Translation2d(0.5, direction);
                co.yield();
            }
            drive.runVelocity(new ChassisVelocities(0, 0, 0));
        }).named("DRIVE CIRCLE");
    }

    public Command spin(double time) {
        return drive.run(co -> {
            drive.runVelocity(new ChassisVelocities(0, 0, 1));
            co.wait(Seconds.of(time));
            drive.runVelocity(new ChassisVelocities(0, 0, 0));
        }).named("SPIN " + time + "s");
    }






    // CHARACTERIZATION BELOW =====================================================================





    private ArrayList<Double> velocitySamples = new ArrayList<Double>();
    private ArrayList<Double> voltageSamples = new ArrayList<Double>();

    /**
    * Measures the velocity feedforward constants for the drive motors.
    *
    * <p>This command should only be used in voltage control mode.
    */
    public Command feedforwardCharacterization() {
        return drive.run(co -> {
            Timer timer = new Timer();

            velocitySamples.clear();
            voltageSamples.clear();

            // Allow modules to orient
            drive.runCharacterization(0.0);
            co.wait(Seconds.of(FF_START_DELAY));

            // Start timer
            timer.restart();        

            // Accelerate and gather data
            while(true) {
                double voltage = timer.get() * FF_RAMP_RATE;
                drive.runCharacterization(voltage);
                velocitySamples.add(drive.getFFCharacterizationVelocity());
                voltageSamples.add(voltage);
                co.yield();
            }

        }).whenCanceled(() -> {
            // When cancelled, calculate and print results
            int n = velocitySamples.size();
            double sumX = 0.0;
            double sumY = 0.0;
            double sumXY = 0.0;
            double sumX2 = 0.0;
            for (int i = 0; i < n; i++) {
                sumX += velocitySamples.get(i);
                sumY += voltageSamples.get(i);
                sumXY += velocitySamples.get(i) * voltageSamples.get(i);
                sumX2 += velocitySamples.get(i) * velocitySamples.get(i);
            }
            double kS = (sumY * sumX2 - sumX * sumXY) / (n * sumX2 - sumX * sumX);
            double kV = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);

            Tunables.publish("FF Characterization/kS", TunableDouble.createConfig(kS, TunableConfig.of(TunableOption.IMMUTABLE)));
            Tunables.publish("FF Characterization/kV", TunableDouble.createConfig(kV, TunableConfig.of(TunableOption.IMMUTABLE)));

            // NumberFormat formatter = new DecimalFormat("#0.00000");
            // System.out.println("********** Drive FF Characterization Results **********");
            // System.out.println("\tkS: " + formatter.format(kS));
            // System.out.println("\tkV: " + formatter.format(kV));
        })
        .named("FF CHARACTERIZATION");
    }

    private WheelRadiusCharacterizationState state = new WheelRadiusCharacterizationState();

/** Measures the robot's wheel radius by spinning in a circle. */
    public Command wheelRadiusCharacterization() {
        return drive.run(co -> {
            SlewRateLimiter limiter = new SlewRateLimiter(WHEEL_RADIUS_RAMP_RATE);
            state = new WheelRadiusCharacterizationState();

            co.await(
                Command.parallel(
                    // Drive control command
                    drive.run(co2 -> {
                        // Reset acceleration limiter
                        limiter.reset(0.0);

                        // Turn in place, accelerating up to full speed
                        while(true) {
                            double speed = limiter.calculate(WHEEL_RADIUS_MAX_VELOCITY);
                            drive.runVelocity(new ChassisVelocities(0, 0, speed));
                            co2.yield();
                        }
                    }).named("TURN IN PLACE"),

                    // Measurement command
                    Command.noRequirements(co2 -> {
                        // Wait for modules to fully orient before starting measurement
                        co2.wait(Seconds.of(1.));

                        // Record starting measurement
                        state.positions = drive.getWheelRadiusCharacterizationPositions();
                        state.lastAngle = drive.getRotation();
                        state.gyroDelta = 0.0;

                        // Update gyro delta
                        while(true) {
                            Rotation2d rotation = drive.getRotation();
                            state.gyroDelta += Math.abs(rotation.minus(state.lastAngle).getRadians());
                            state.lastAngle = rotation;
                            co2.yield();
                        }
                    }).named("MEASURE ROTATION")
                ).named("TURN IN PLACE")
            );
        }).whenCanceled(() -> {
            // When cancelled, calculate and print results
            double[] positions = drive.getWheelRadiusCharacterizationPositions();
            double wheelDelta = 0.0;
            for (int i = 0; i < 4; i++) {
                wheelDelta += Math.abs(positions[i] - state.positions[i]) / 4.0;
            }
            double wheelRadius = (state.gyroDelta * DriveConstants.DRIVE_BASE_RADIUS) / wheelDelta;

            Tunables.publish("Radius Characterization/Wheel Delta Rad", TunableDouble.createConfig(wheelDelta, TunableConfig.of(TunableOption.IMMUTABLE)));
            Tunables.publish("Radius Characterization/Gyro Delta Rad", TunableDouble.createConfig(state.gyroDelta, TunableConfig.of(TunableOption.IMMUTABLE)));
            Tunables.publish("Radius Characterization/Wheel Radius in", TunableDouble.createConfig(UnitConversions.metersToInches(wheelRadius), TunableConfig.of(TunableOption.IMMUTABLE)));

            // NumberFormat formatter = new DecimalFormat("#0.000");
            
            // System.out.println(
            //     "********** Wheel Radius Characterization Results **********");
            // System.out.println(
            //     "\tWheel Delta: " + formatter.format(wheelDelta) + " radians");
            // System.out.println(
            //     "\tGyro Delta: " + formatter.format(state.gyroDelta) + " radians");
            // System.out.println(
            //     "\tWheel Radius: "
            //     + formatter.format(wheelRadius)
            //     + " meters, "
            //     + formatter.format(UnitConversions.metersToInches(wheelRadius))
            //     + " inches");
        })
        .named("WHEEL RADIUS CHARACTERIZATION");
    }

    private static class WheelRadiusCharacterizationState {
        double[] positions = new double[4];
        Rotation2d lastAngle = Rotation2d.ZERO;
        double gyroDelta = 0.0;
    }
}
