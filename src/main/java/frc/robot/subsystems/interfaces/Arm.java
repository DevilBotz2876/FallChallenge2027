package frc.robot.subsystems.interfaces;

import edu.wpi.first.math.controller.ArmFeedforward;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.wpilibj.util.Color;
import edu.wpi.first.wpilibj.util.Color8Bit;

public interface Arm {
  public static class ArmSettings {
    public double SimpleMotorFeedforward;
    public double armLength;
    public double minAngleInDegrees;
    public double maxAngleInDegrees;
    public double angleSetpointTolerance;
    public double startingAngleInRadians;
    public double moiKgMetersSquared;
    public double maxVelocityInDegreesPerSecond;
    public double maxAccelerationInDegreesPerSecondSquared;
    public double carriageMassKg;
    public DCMotor motor = DCMotor.getNEO(1);
public ArmFeedforward feedforward = new ArmFeedforward(angleSetpointTolerance, moiKgMetersSquared, SimpleMotorFeedforward);
public boolean simulateGravity;
    // Sim stuff goes here 
public Color8Bit color = new Color8Bit(Color.kRed);
  } 
  /**
   * Returns the current arm angle
   *
   * @return the current arm angle in degrees
   */  
  public double getCurrentAngle();

  /**
   * Sets the target angle for the arm
   *
   * @param angle the target angle in degrees
   */
    public void setTargetAngle(double angle);

    /**
     * Returns the target angle for the arm
     *
     * @return the target angle in degrees
     */
    public double getTargetAngle();

    /**
     * Checks if the arm is at its target angle
     *
     * @return true if the arm is at its target angle, false otherwise
     */
    public boolean isAtSetpoint();

    /**
     * Returns the current velocity of the arm
     *
     * @return the current velocity of the arm in degrees per second
     */
public boolean isAtMaxLimit();

  /**
   * @return true if arm angle is at (or less than) the min limit
   */
  public boolean isAtMinLimit();
    /**
     * Returns the current velocity of the arm
     *
     * @return the current velocity of the arm in degrees per second
     */
    public double getCurrentVelocity();
    /**
     * Returns the arm settings
     *
     * @return the current arm settings
     */

    public ArmSettings getSettings();
}

