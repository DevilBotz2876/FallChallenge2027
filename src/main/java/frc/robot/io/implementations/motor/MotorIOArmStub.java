package frc.robot.io.implementations.motor;
import edu.wpi.first.math.system.plant.LinearSystemId;
import edu.wpi.first.wpilibj.simulation.ArmSim;
import frc.robot.subsystems.interfaces.Arm;
import frc.robot.subsystems.interfaces.Arm.ArmSettings;

public class MotorIOArmStub extends MotorIOBase {
  private final ArmSim armSim;
  private double appliedVolts = 0;
  private final ArmSettings armsettings;

  public MotorIOArmStub(MotorIOBaseSettings motorSettings, ArmSettings armSettings) {
    super(motorSettings);

    armSim =
        new ArmSim(
            LinearSystemId.createArmSystem(
                armSettings.motor,
                armSettings.moiKgMetersSquared,
                armSettings.maxAngleInRadians,
                motorSettings.motor.gearing),
            armSettings.motor);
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
    inputs.velocityRadPerSec = armSim.getAngularVelocityRadPerSec();
    inputs.accelerationRadPerSecSq = armSim.getAngularAccelerationRadPerSecSq();

    super.updateInputs(inputs);
  }

  /* Flywheels should only be used with setVelocity, so here we override the setPosition functionality to prevent an erroneous call to it */

  @Override
  public final boolean setPosition(double position, double ffVolts) {
    return false;
  }

  @Override
  public void resetEncoder(double positionRad) {
    System.out.println("Resetting encoder for an arm is not supported!");
  }
}
   


 