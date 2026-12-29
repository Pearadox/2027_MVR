package first.robot;

import org.wpilib.command3.Command;
import org.wpilib.command3.Scheduler;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.opmode.Autonomous;
import org.wpilib.opmode.OpMode;
import org.wpilib.opmode.Teleop;
import org.wpilib.opmode.Utility;

import first.robot.subsystems.hopper.HopperConstants.HopperStates;

public class OpModeContainer {
    
    @Teleop
    public static class Comp implements OpMode {

        public Comp(Robot r) {
            r.driveCommands.setDriveDefaultCommand(r.driveCommands.joystickDrive(
                () -> r.driver.getLeftX(),
                () -> r.driver.getLeftY(),
                () -> r.driver.getRightX()));

            // TODO(2027 beta field origin): this sets heading 0 (facing +x) whatever the alliance; with JOYSTICK DRIVE flipping for red, a red driver likely needs 180 here.
            r.driver.menu().onTrue(Command.requiring(r.drive).executing(co -> {
                r.drive.setPose(new Pose2d(r.drive.getPose().getTranslation(), new Rotation2d()));
            }).named("RESET HEADING"));

            // Hold right bumper to run the hopper forward, left bumper to run it in reverse
            r.driver.rightBumper().whileTrue(r.hopper.applyState(HopperStates.FWD));
            r.driver.leftBumper().whileTrue(r.hopper.applyState(HopperStates.REV));

            // Hold A to turn and face the AprilTag camera 0 sees; the left stick still drives
            r.driver.a().whileTrue(r.driveCommands.joystickDriveFacingTag(
                () -> r.driver.getLeftX(),
                () -> r.driver.getLeftY(),
                () -> r.driver.getRightX(),
                () -> r.vision.hasTarget(0),
                () -> r.vision.getTargetX(0).getDegrees()));
        }

        // @Override public void disabledPeriodic() {}
        @Override public void start() {}
        // @Override public void periodic() {}
        // @Override public void end() {}
        // @Override public void close() {}
    }

    public static class Auto implements OpMode {
        private final Command auto;
        public Auto(Command c) {
            auto = c;
        }

        @Override public void start() {Scheduler.getDefault().schedule(auto);}
    }

    public static OpMode generateAuto(Command autoCommand) {
        return new Auto(autoCommand);
    }

    @Utility
    public static class Functional implements OpMode {
        private final Command functionalSM;

        public Functional(Robot r) {
            functionalSM = Command.sequence(
                r.driveCommands.driveCircle(),
                r.driveCommands.spin(5)
            ).withAutomaticName();
        }

        @Override public void start() {Scheduler.getDefault().schedule(functionalSM);}

    }

    @Utility
    public static class CharacterizeFF implements OpMode {
        private final Command characterization;

        public CharacterizeFF(Robot r) {
            characterization = r.driveCommands.feedforwardCharacterization();
        }

        @Override public void start() {Scheduler.getDefault().schedule(characterization);}
        
    }

    @Utility
    public static class CharacterizeWheels implements OpMode {
        private final Command characterization;
        
        public CharacterizeWheels(Robot r) {
            characterization = r.driveCommands.wheelRadiusCharacterization();
        }

        @Override public void start() {Scheduler.getDefault().schedule(characterization);}
    }

}
