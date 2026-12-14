package frc.robot.io.implementations.motor;

import edu.wpi.first.wpilibj.simulation.ElevatorSim;
import frc.robot.subsystems.interfaces.Telescope.TelescopeSettings;

/**
 * A "Stub" implementation of a MotorIO that can be used for initial software bring-up/testing in
 * simulation. Simulates the physics of an Elevator connected via a rope/pulley to translated
 * rotational motion to linear motion.
 */
public class MotorIOTelescopeStub extends MotorIOBase {
  private final ElevatorSim telescopeSim;
  private double appliedVolts = 0;
  private final TelescopeSettings telescopeSettings;

  /** Constructor that allows setting whether the motor is inverted */
  public MotorIOTelescopeStub(MotorIOBaseSettings motorSettings, TelescopeSettings telescopeSettings) {
    super(motorSettings);
    this.telescopeSettings = telescopeSettings;

    // Simulate a Kraken X60 motor with the shaft connected to a mechanism with the specified moment
    // of inertia and gear ratio
    telescopeSim =
        new ElevatorSim(
            telescopeSettings.motor,
            motorSettings.motor.gearing,
            telescopeSettings.carriageMassKg,
            motorSettings.motor.drumRadiusMeters,
            telescopeSettings.minLengthInMeters,
            telescopeSettings.maxLengthInMeters,
            telescopeSettings.simulateGravity,
            telescopeSettings.startingLengthInMeters);
  }

  @Override
  public void setVoltage(double volts) {
    appliedVolts = calculateSafeVoltage(volts, settings.motor.inverted);
  }

  @Override
  public void updateInputs(MotorIOInputs inputs) {
    telescopeSim.setInputVoltage(appliedVolts);
    telescopeSim.update(0.02);

    inputs.appliedVolts = appliedVolts;
    inputs.currentAmps = telescopeSim.getCurrentDrawAmps();
    inputs.velocityRadPerSec =
        telescopeSim.getVelocityMetersPerSecond() / settings.motor.drumRadiusMeters;
    inputs.positionRad = telescopeSim.getPositionMeters() / settings.motor.drumRadiusMeters;

    // Simulate limit switch behavior
    if (inputs.positionMeters < telescopeSettings.minLengthInMeters) {
      inputs.reverseLimit = true;
    } else {
      inputs.reverseLimit = false;
    }

    if (inputs.positionMeters > telescopeSettings.maxLengthInMeters) {
      inputs.forwardLimit = true;
    } else {
      inputs.forwardLimit = false;
    }

    super.updateInputs(inputs);
  }

  /* Telescopes should only be used with setPosition, so here we override the setVelocity functionality to prevent an erroneous call to it */

  @Override
  public final boolean setVelocity(double velocityRadPerSec, double ffVolts) {
    return false;
  }
}
