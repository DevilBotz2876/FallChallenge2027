package frc.robot.io.implementations.motor;

import edu.wpi.first.wpilibj.simulation.SingleJointedArmSim;
import frc.robot.subsystems.interfaces.Arm.ArmSettings;

/**
 * A "Stub" implementation of a MotorIO that can be used for initial software bring-up/testing in
 * simulation. Simulates the physics of a single jointed arm.
 */
public class MotorIOArmStub extends MotorIOBase {
  private final SingleJointedArmSim armSim;
  private double appliedVolts = 0;
  private final ArmSettings armSettings;

  /** Constructor that allows setting whether the motor is inverted */
  public MotorIOArmStub(MotorIOBaseSettings motorSettings, ArmSettings armSettings) {
    super(motorSettings);
    this.armSettings = armSettings;

    armSim =
        new SingleJointedArmSim(
            armSettings.motor,
            motorSettings.motor.gearing,
            armSettings.moiKgMetersSquared,
            armSettings.armLengthInMeters,
            Math.toRadians(armSettings.minAngleInDegrees),
            Math.toRadians(armSettings.maxAngleInDegrees),
            armSettings.simulateGravity,
            Math.toRadians(armSettings.startingAngleInDegrees));
  }

  @Override
  public void setVoltage(double volts) {
    appliedVolts = calculateSafeVoltage(volts, settings.motor.inverted);
  }

  @Override
  public void updateInputs(MotorIOInputs inputs) {
    armSim.setInputVoltage(appliedVolts);
    armSim.update(0.02);

    inputs.appliedVolts = appliedVolts;
    inputs.currentAmps = armSim.getCurrentDrawAmps();
    inputs.velocityRadPerSec = armSim.getVelocityRadPerSec();
    inputs.positionRad = armSim.getAngleRads();

    // Simulate limit switch behavior
    inputs.reverseLimit = inputs.positionRad < Math.toRadians(armSettings.minAngleInDegrees);
    inputs.forwardLimit = inputs.positionRad > Math.toRadians(armSettings.maxAngleInDegrees);

    super.updateInputs(inputs);
  }

  /* Arms should only be used with setPosition, so here we override the setVelocity functionality to prevent an erroneous call to it */

  @Override
  public final boolean setVelocity(double velocityRadPerSec, double ffVolts) {
    return false;
  }
}