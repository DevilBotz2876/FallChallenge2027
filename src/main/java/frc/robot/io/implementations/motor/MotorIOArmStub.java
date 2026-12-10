package frc.robot.io.implementations.motor;

import edu.wpi.first.wpilibj.simulation.ElevatorSim;
import edu.wpi.first.wpilibj.simulation.FlywheelSim;
import edu.wpi.first.wpilibj.simulation.SingleJointedArmSim;
import frc.robot.subsystems.interfaces.Arm.ArmSettings;
import frc.robot.subsystems.interfaces.Elevator.ElevatorSettings;

/**
 * A "Stub" implementation of a MotorIO that can be used for initial software bring-up/testing in
 * simulation. Simulates the physics of an Elevator connected via a rope/pulley to translated
 * rotational motion to linear motion.
 */
public class MotorIOArmStub extends MotorIOBase {
  private final SingleJointedArmSim armSim;
  private double appliedVolts = 0;
  private final ArmSettings armSettings;

  /** Constructor that allows setting whether the motor is inverted */
  public MotorIOArmStub(MotorIOBaseSettings motorSettings, ArmSettings armSettings) {
    super(motorSettings);
    this.armSettings = armSettings;

    // Simulate a Kraken X60 motor with the shaft connected to a mechanism with the specified moment
    // of inertia and gear ratio
    armSim =
        new SingleJointedArmSim(
            armSettings.motor,
            motorSettings.motor.gearing,
            armSettings.carriageMassKg,
            motorSettings.motor.drumRadiusMeters,
            armSettings.minAngleInDegrees,
            armSettings.maxAngleInDegrees,
            armSettings.simulateGravity,
            armSettings.startingAngleInDegrees);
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
    inputs.velocityRadPerSec =
        armSim.getVelocityRadPerSec() / settings.motor.drumRadiusMeters;
    inputs.positionRad = armSim.getAngleRads() / settings.motor.drumRadiusMeters;
    // Simulate limit switch behavior
    if (inputs.positionDegrees <= armSettings.minAngleInDegrees) {
      inputs.reverseLimit = true;
    } else {
      inputs.reverseLimit = false;
    }

    if (inputs.positionDegrees >= armSettings.maxAngleInDegrees) {
      inputs.forwardLimit = true;
    } else {
      inputs.forwardLimit = false;
    }

    super.updateInputs(inputs);
  }

  /* Elevators should only be used with setPosition, so here we override the setVelocity functionality to prevent an erroneous call to it */

  @Override
  public final boolean setVelocity(double velocityRadPerSec, double ffVolts) {
    return false;
  }
}
