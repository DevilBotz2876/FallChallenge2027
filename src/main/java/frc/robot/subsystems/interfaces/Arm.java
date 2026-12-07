package frc.robot.subsystems.interfaces;

import edu.wpi.first.math.controller.ArmFeedforward;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.wpilibj.util.Color;
import edu.wpi.first.wpilibj.util.Color8Bit;

public interface Arm {
    public static class ArmSettings{
    double armLength;
    double minAngle;
    double maxAngle;
    double angleSetpointTolerance;

    public double minAngleInDegrees = 0.0;
    public double maxAngleInDegrees = 1.0;
    public double startingAngleInDegrees = 0.0;

    public double maxVelocityInRadiansPerSecond = 0.3;
    public double maxAccelerationInRadiansPerSecondSquared = 0.3;

    public double targetAngleToleranceInDegrees = 0.01;
  
 // feedforward is in *meter* units
    public ArmFeedforward feedforward =
        new ArmFeedforward(
            0, 0, 0); // These feedforward values assume the native Motor units of *radians*.

    // 2D Graphic Params
    public Color8Bit color = new Color8Bit(Color.kWhite);

    // Elevator Simulation Settings
    public DCMotor motor = DCMotor.getNEO(1);
    public boolean simulateGravity = true;
    public double carriageMassKg =
        1.0; // The weight of the moveable portion of the elevator mechanism
  }
// Returns the current angle the arm is positioned at
public double getCurrentAngle();

// Tells the arm the angle it should rotate towards
public void setTargetAngle(double angle);

// Returns the angle the arm should rotate towards
public double getTargetAngle();

// Checks whether the arm has reached the target angle
public boolean isAtSetpoint();

// Returns the rate, in radians, the arm is rotating at
public double getCurrentVelocity();

// Returns the arm's settings
public ArmSettings getSettings();

// Returns if the arm is at its max limit
public boolean isAtMaxLimit();

// Returns if the arm is at its min limit
public boolean isAtMinLimit();
}
