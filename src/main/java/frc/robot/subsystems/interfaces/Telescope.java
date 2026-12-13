package frc.robot.subsystems.interfaces;

import edu.wpi.first.math.controller.ElevatorFeedforward;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.wpilibj.util.Color;
import edu.wpi.first.wpilibj.util.Color8Bit;

public interface Telescope {
    public static class TelescopeSettings {
        public double SimpleMotorFeedforward;
        public double minLengthInMeters;
        public double maxLengthInMeters;
        public double SetpointPositionTolerance;
        public double startingLengthInMeters;
        public double maxVelocityInMetersPerSecond;
        public double maxAccelerationInMetersPerSecondSquared;
         // Sim stuff goes here 

         public boolean simulateGravity;
         public double carriageMassKg;
         public double moiKgMetersSquared;
         public DCMotor motor = DCMotor.getNEO(1);
         public ElevatorFeedforward feedforward = new ElevatorFeedforward(0, 0, 0);
    // Sim stuff goes here 
public Color8Bit color = new Color8Bit(Color.kRed);
    } 
    /**
     * Returns the current length of the telescope
     *
     * @return the current length of the telescope
     */
        public double getCurrentLength();
    
        /**
         * Sets the target length for the telescope
         *
         * @param length the target length
         */
        public void setTargetLength(double meters);
    
        /**
         * Returns the target length for the telescope
         *
         * @return the target length
         */
        public double getTargetLength();
    
        /**
         * Checks if the telescope is at its target length
         *
         * @return true if the telescope is at its target length, false otherwise
         */
        public boolean isAtSetpoint();

        /**
         *returns true if elevator height is greater than or equal to the max limit
         */

        public boolean isAtMaxLimit();

  /**
   * @return true if elevator height is at (or less than) the min limit
   */
  public boolean isAtMinLimit();
        /**
         * Returns the current velocity of the telescope
         *
         * @return the current velocity of the telescope
         */
    
        public double getCurrentVelocity();
        
        /**
         * Returns the telescope settings
         *
         * @return the current telescope settings
         */
    
        public TelescopeSettings getSettings();
    
}
