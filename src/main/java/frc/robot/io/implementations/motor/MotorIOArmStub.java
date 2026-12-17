package frc.robot.io.implementations.motor;
import edu.wpi.first.math.system.plant.LinearSystemId;
import edu.wpi.first.wpilibj.simulation.SingleJointedArmSim;
import frc.robot.subsystems.interfaces.Arm;
import frc.robot.subsystems.interfaces.Arm.ArmSettings;

public class MotorIOArmStub extends MotorIOBase {
  private final SingleJointedArmSim  armSim;
  private double appliedVolts = 0;
  private final ArmSettings armsettings;

  public MotorIOArmStub(MotorIOBaseSettings motorSettings, ArmSettings armSettings) {
    super(motorSettings);
    this.armsettings = armSettings;
    armSim =
        new SingleJointedArmSim(
            LinearSystemId.createSingleJointedArmSystem(
                armSettings.motor,
                armSettings.moiKgMetersSquared,
                motorSettings.motor.gearing),
            armSettings.motor, motorSettings.motor.gearing, armSettings.armLength, armSettings.minAngleInDegrees, armSettings.maxAngleInDegrees, false, armSettings.startingAngleInRadians, null);
    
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
    inputs.accelerationRadPerSecSq = armSim.getVelocityRadPerSec();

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
   


 