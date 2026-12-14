package frc.robot.subsystems.interfaces;

import edu.wpi.first.math.controller.ElevatorFeedforward;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.wpilibj.util.Color;
import edu.wpi.first.wpilibj.util.Color8Bit;

public interface Telescope {
  public static class TelescopeSettings {
    public double minLengthInMeters = 0.0;
    public double maxLengthInMeters = 1.0;
    public double startingLengthInMeters = 0.0;

    public double maxVelocityInMetersPerSecond = 0.3;
    public double maxAccelerationInMetersPerSecondSquared = 0.3;

    public double targetLengthToleranceInMeters = 0.01;

    // feedforward is in *meter* units
    public ElevatorFeedforward feedforward =
        new ElevatorFeedforward(
            0, 0, 0); // These feedforward values assume the native Motor units of *radians*.

    // 2D Graphic Params
    public Color8Bit color = new Color8Bit(Color.kWhite);

    // Elevator Simulation Settings
    public DCMotor motor = DCMotor.getNEO(1);
    public boolean simulateGravity = true;
    public double carriageMassKg = 1.0;
  }

  /**
   * Returns the current telescope length
   *
   * @return the current telescope length in meters
   */
  public double getCurrentLength();

  /**
   * Returns the desired telescope length
   *
   * @return the desired target length in meters
   */
  public double getTargetLength();

  /**
   * Sets the desired target telescope length
   *
   * @param meters the desired target length in meters
   */
  public void setTargetLength(double meters);

  /**
   * @return true if telescope length is at (or greater than) the max limit
   */
  public boolean isAtMaxLimit();

  /**
   * @return true if telescope length is at (or less than) the min limit
   */
  public boolean isAtMinLimit();

  /**
   * @return true if the current telescope length is at the desired target length
   */
  public boolean isAtSetpoint();

  /**
   * Returns the telescope settings
   *
   * @return the current telescope settings
   */
  public TelescopeSettings getSettings();
}
