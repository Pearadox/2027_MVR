package first.robot.subsystems.hopper;

import first.robot.subsystems.hopper.HopperConstants.HopperInputs;

public interface HopperIO {
  public default HopperInputs updateInputs() {
    return new HopperInputs();
  }

  public default void setVoltage(double volts) {}
}
