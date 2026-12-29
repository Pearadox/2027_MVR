package first.robot.subsystems.hopper;

import com.ctre.phoenix6.controls.VoltageOut;

import first.robot.subsystems.hopper.HopperConstants.HopperInputs;
import first.robot.util.PearadoxTalonFX;
import first.robot.util.EnergyTracker.Subsystem;

public abstract class HopperIOTalonFX implements HopperIO {
    protected final PearadoxTalonFX hopper;

    protected final VoltageOut voltageOut;

    public HopperIOTalonFX() {
        hopper = new PearadoxTalonFX(HopperConstants.HOPPER_ID,
            HopperConstants.CAN_BUS,
            HopperConstants.CONFIG(),
            Subsystem.HOPPER);

        voltageOut = new VoltageOut(0);
    }

    public HopperInputs updateInputs() {
        return new HopperInputs(
            hopper.getData()
        );
    }

    public void setVoltage(double voltage) {
        hopper.setControl(voltageOut.withOutput(voltage));
    }
}
