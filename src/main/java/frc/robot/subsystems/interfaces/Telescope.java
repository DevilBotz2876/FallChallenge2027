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
    public double maxVelocityInMetersPerSecond = 1.0;
    public double maxAccelerationInMetersPerSecondSquared = 1.0;
    
    public double maxVelocityInDegreesPerSecond = 360; //unsure
    public double maxAccelerationInDegreesPerSecondSquared = 1440; //was 8 * Math.PI

    public double setpointPositionToleranceInMeters = 0.1; //unsure

    // feedforward is in *radian* units
    public ElevatorFeedforward feedforward =
        new ElevatorFeedforward(
            0, 0, 0); // These feedforward values assume the native Motor units of *radians*.

    // 2D Graphic Params
    public Color8Bit color = new Color8Bit(Color.kWhite);

    // Flywheel Simulation Settings
    public DCMotor motor = DCMotor.getNEO(1);
    public boolean simulateGravity = true;
    public double carriageMassKg = 1.0; //add weight of telescoping arm
    public double moiKgMetersSquared = 0.025; // The moment of inertia of the winch
  }



/**
   
   * @return 
   */
  public double getCurrentLength();


/**
   *
   * @param height 
   */
  public void setTargetLength(double meters); 

  /**
   * 
   *
   * @return 
   */
  public double getTargetLength();

/**
   * @return true if telescope length is at (or greater than) the max limit
   */
  public boolean isAtMaxLimit();

/**
   * @return true if telescope length is at (or less than) the min limit
   */
  public boolean isAtMinLimit();


/**
   * @return 
   */
  public boolean isAtSetpoint();

/**
   *
   * @return 
   */
  //public double getCurrentVelocity();

   /**
   * Returns the telescope settings
   *
   * @return the current telescope settings
   */
  public TelescopeSettings getSettings();  

}