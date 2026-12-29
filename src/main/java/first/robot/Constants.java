package first.robot;

import org.wpilib.framework.RobotBase;

public class Constants {

    public enum Mode {
        REAL,
        SIM,
        REPLAY
    }

    public static final Mode simMode = Mode.SIM;

    public static final Mode currentMode = RobotBase.isReal() ? Mode.REAL : simMode;
    // public static final Mode currentMode = simMode;

    public static final double LOOP_FREQ_HZ = 50;
    public static final double LOOP_PERIOD_SEC = 1 / LOOP_FREQ_HZ;
}
