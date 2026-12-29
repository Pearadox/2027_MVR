package first.robot.subsystems.hopper;

import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.telemetry.Telemetry;

import first.robot.subsystems.hopper.HopperConstants.HopperInputs;
import first.robot.subsystems.hopper.HopperConstants.HopperStates;

public class Hopper implements Mechanism {

    private final HopperIO io;

    private HopperInputs inputs = new HopperInputs();

    private HopperStates state = HopperStates.IDLE;

    private double setpointVoltage = 0.0;

    public Hopper(HopperIO io) {
        this.io = io;

        // when nothing else is running the hopper, command it to 0 V
        setDefaultCommand(applyState(HopperStates.IDLE));
    }

    public void logIO() {
        inputs = io.updateInputs();
        Telemetry.log("Inputs/Hopper", inputs);

        Telemetry.log("Mechanisms/Hopper/State", state.name());
        Telemetry.log("Mechanisms/Hopper/Setpoint V", setpointVoltage);
        Telemetry.log("Mechanisms/Hopper/Voltage", inputs.hopperData().appliedVolts());
        Telemetry.log("Mechanisms/Hopper/RPS", getRPS());
    }

    public Command applyState(HopperStates state) {
        return run(co -> {
            this.state = state;
            setpointVoltage = state.voltage;
            io.setVoltage(setpointVoltage);
            // hold until interrupted, so whileTrue owns the hopper until the button is released
            while(true) {
                co.yield();
            }
        }).named("HOPPER " + state.name());
    }

    public HopperStates getState() {
        return state;
    }

    public double getRPS() {
        return inputs.hopperData().velocity() / HopperConstants.REDUCTION;
    }
}
