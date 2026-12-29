package first.robot.subsystems.hopper;

import org.wpilib.hardware.bus.CANPort;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;

import first.robot.util.PearadoxTalonFX.MotorData;

public class HopperConstants {

    public static enum HopperStates {
        IDLE(0),
        FWD(5),
        REV(-5)
        ;

        public final double voltage;

        private HopperStates(double voltage) {
            this.voltage = voltage;
        }
    }

    // Systemcore's own CAN bus 1 (the swerve is on the CANivore)
    public static final CANPort CAN_PORT = CANPort.CAN_S1;
    public static final CANBus CAN_BUS = new CANBus(CAN_PORT);

    public static final int HOPPER_ID = 42;

    public static final double REDUCTION = 9.0;

    public static final TalonFXConfiguration CONFIG() {
        TalonFXConfiguration config = new TalonFXConfiguration();

        config.CurrentLimits.StatorCurrentLimitEnable = true;
        config.CurrentLimits.StatorCurrentLimit = 60;
        config.CurrentLimits.SupplyCurrentLimitEnable = true;
        config.CurrentLimits.SupplyCurrentLimit = 50;

        config.MotorOutput.Inverted = InvertedValue.Clockwise_Positive;
        config.MotorOutput.NeutralMode = NeutralModeValue.Coast;

        return config;
    }

    public final record HopperInputs(
        MotorData hopperData
    ) {
        public HopperInputs() {
            this(new MotorData());
        }
    }
}
