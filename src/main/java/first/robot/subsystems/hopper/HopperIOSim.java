package first.robot.subsystems.hopper;

import com.ctre.phoenix6.sim.TalonFXSimState;
import first.robot.Constants;
import first.robot.subsystems.hopper.HopperConstants.HopperInputs;
import org.wpilib.math.system.DCMotor;
import org.wpilib.math.system.Models;
import org.wpilib.math.util.UnitConversions;
import org.wpilib.simulation.FlywheelSim;

public class HopperIOSim extends HopperIOTalonFX {
  private final FlywheelSim hopperPhysicsSim =
      new FlywheelSim(
          Models.angularVelocityFromPhysicalConstants(
              DCMotor.getKrakenX60Foc(1),
              (0.5)
                  * (UnitConversions.lbsToKilograms(1))
                  * (Math.pow(UnitConversions.inchesToMeters(1), 2)),
              HopperConstants.REDUCTION),
          DCMotor.getKrakenX60Foc(1));

  private double hopperPosition;

  private final TalonFXSimState hopperSimState;

  public HopperIOSim() {
    super();
    hopperSimState = hopper.getSimState();
  }

  @Override
  public HopperInputs updateInputs() {
    hopperSimState.setSupplyVoltage(12);
    hopperPhysicsSim.setInputVoltage(hopperSimState.getMotorVoltage());

    hopperPhysicsSim.update(Constants.LOOP_PERIOD_SEC);

    hopperPosition +=
        hopperPhysicsSim.getAngularVelocity()
            * Constants.LOOP_PERIOD_SEC
            * HopperConstants.REDUCTION;
    hopperSimState.setRawRotorPosition(UnitConversions.radiansToRotations(hopperPosition));
    hopperSimState.setRotorVelocity(
        UnitConversions.radiansToRotations(hopperPhysicsSim.getAngularVelocity())
            * HopperConstants.REDUCTION);

    return new HopperInputs(hopper.getData());
  }
}
