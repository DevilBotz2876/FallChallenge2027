package frc.robot.subsystems.implementations.motor;

import edu.wpi.first.math.trajectory.TrapezoidProfile;
import edu.wpi.first.math.trajectory.TrapezoidProfile.Constraints;
import edu.wpi.first.math.trajectory.TrapezoidProfile.State;
import edu.wpi.first.util.sendable.SendableBuilder;
import edu.wpi.first.wpilibj.smartdashboard.Mechanism2d;
import edu.wpi.first.wpilibj.smartdashboard.MechanismLigament2d;
import edu.wpi.first.wpilibj.smartdashboard.MechanismRoot2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj.util.Color;
import edu.wpi.first.wpilibj.util.Color8Bit;
import frc.robot.io.interfaces.MotorIO;
import frc.robot.subsystems.interfaces.Arm;
import frc.robot.subsystems.interfaces.Arm.ArmSettings;
import edu.wpi.first.math.util.Units;

import org.littletonrobotics.junction.Logger;

public class ArmMotorSubsystem extends MotorSubsystem implements Arm {
  private final ArmSettings settings;
  private double targetAngleDegrees = 0;
  private double targetAngleRad = 0;

    /* 2D Simulation */
  private final Mechanism2d mech2d;
  private final MechanismLigament2d armSegment;

  private TrapezoidProfile.Constraints motionProfileConstraintsDegrees = new Constraints(0, 0);

  public ArmMotorSubsystem(MotorIO io, String name, ArmSettings settings) {
    super(io, "Arm[" + name + "]");
    this.settings = settings;


    resetEncoder(Units.degreesToRadians(settings.startingAngleInDegrees));
    setMotionProfileConstraintsDegrees(
        new Constraints(
            settings.maxVelocityInDegreesPerSecond,
            settings.maxAccelerationInDegreesPerSecondSquared));

  double sim2dSize = settings.armLengthInMeters * 64; 
  mech2d = new Mechanism2d(sim2dSize, sim2dSize);

    // The pivot point, at the bottom center of the canvas
    MechanismRoot2d armRoot = mech2d.getRoot(getName() + "Root", sim2dSize /2, 0);

    // The arm itself: a line of the arm's length, starting at the starting angle
    armSegment =
        armRoot.append(
            new MechanismLigament2d(
                getName() + "Segment",
                sim2dSize / 2,
                settings.startingAngleInDegrees,
                6,
                settings.color));

    SmartDashboard.putData(getName() + "/2D Simulation", mech2d);
  }

@Override
  public void periodic() {
    if (motionProfileEnabled) {
      io.setPosition(
          nextState.position, settings.feedforward.calculate(nextState.position, nextState.velocity));

      Logger.recordOutput(getName() + "/targetMotionProfiledAngleRad", nextState.position);
      Logger.recordOutput(
          getName() + "/targetMotionProfiledAngleDegrees", Math.toDegrees(nextState.position));
      Logger.recordOutput(getName() + "/targetMotionProfiledVelocityRadPerSec", nextState.velocity);
      Logger.recordOutput(
          getName() + "/targetMotionProfiledVelocityDegreesPerSec",
          Math.toDegrees(nextState.velocity));

      nextState = motionProfile.calculate(0.02, nextState, targetState);
    }

    super.periodic();
    Logger.recordOutput(getName() + "/targetAngleDegrees", targetAngleDegrees);
    Logger.recordOutput(getName() + "/targetAngleRad", targetAngleRad);

    armSegment.setAngle(getCurrentAngle());
  }

  @Override
  public ArmSettings getSettings() {
    return settings;
  }
  
  @Override
  public double getCurrentAngle() {
    return Math.toDegrees(inputs.positionRad);
  }

@Override
  public void setTargetAngle(double degrees) {
    this.targetAngleDegrees = degrees;
    this.targetAngleRad = Math.toRadians(degrees);

    targetState = new State(this.targetAngleRad, 0);
    if (0 == nextState.velocity) {
      nextState =
          motionProfile.calculate(
              0.02, new State(inputs.positionRad, inputs.velocityRadPerSec), targetState);
    }
    motionProfileEnabled = true;
  }

  @Override
  public double getTargetAngle() {
    return this.targetAngleDegrees;
  }

  @Override
  public boolean isAtMaxLimit() {
    return (getTargetAngle() >= settings.maxAngleInDegrees);
  }

  @Override
  public boolean isAtMinLimit() {
    return (getTargetAngle() <= settings.minAngleInDegrees);
  }

  @Override
  public boolean isAtSetpoint() {
    return (Math.abs(getCurrentAngle() - this.targetAngleDegrees)
        <= settings.targetAngleToleranceInDegrees);
  }

  @Override
  public void initSendable(SendableBuilder builder) {
    super.initSendable(builder);
    builder.addDoubleProperty(
        "motionProfile/maxVelocity (degrees per sec)", this::getMaxVelocity, this::setMaxVelocity);
    builder.addDoubleProperty(
        "motionProfile/maxAcceleration (degrees per sec^2)",
        this::getMaxAcceleration,
        this::setMaxAcceleration);
    builder.addDoubleProperty(
        "feedforward/Ks", () -> null == settings ? 0 : settings.feedforward.getKs(), this::setFFKs);
    builder.addDoubleProperty(
        "feedforward/Kg", () -> null == settings ? 0 : settings.feedforward.getKg(), this::setFFKg);
    builder.addDoubleProperty(
        "feedforward/Kv", () -> null == settings ? 0 : settings.feedforward.getKv(), this::setFFKv);
    builder.addDoubleProperty(
        "feedforward/Ka", () -> null == settings ? 0 : settings.feedforward.getKa(), this::setFFKa);
  }

  private double getMaxVelocity() {
    return null != motionProfileConstraintsDegrees ? motionProfileConstraintsDegrees.maxVelocity : 0;
  }
  
  private void setMaxVelocity(double velocityDegreesPerSec) {
    if (motionProfileConstraintsDegrees.maxVelocity != velocityDegreesPerSec)
      setMotionProfileConstraintsDegrees(
          new Constraints(velocityDegreesPerSec, motionProfileConstraintsDegrees.maxAcceleration));
  }

  private double getMaxAcceleration() {
    return null != motionProfileConstraintsDegrees
        ? motionProfileConstraintsDegrees.maxAcceleration
        : 0;
  }

  private void setMaxAcceleration(double accelerationDegreesPerSecSquared) {
    if (motionProfileConstraintsDegrees.maxAcceleration != accelerationDegreesPerSecSquared)
      setMotionProfileConstraintsDegrees(
          new Constraints(
              motionProfileConstraintsDegrees.maxVelocity, accelerationDegreesPerSecSquared));
  }

  private void setMotionProfileConstraintsDegrees(Constraints constraintsDegrees) {
    this.motionProfileConstraintsDegrees = constraintsDegrees;
    setMotionProfileConstraintsRad(
        new Constraints(
            Math.toRadians(constraintsDegrees.maxVelocity),
            Math.toRadians(constraintsDegrees.maxAcceleration)));
  }
  
  private void setFFKs(double Ks) {
    settings.feedforward.setKs(Ks);
  }

  private void setFFKg(double Kg) {
    settings.feedforward.setKg(Kg);
  }

  private void setFFKv(double Kv) {
    settings.feedforward.setKv(Kv);
  }

  private void setFFKa(double Ka) {
    settings.feedforward.setKa(Ka);
  }

}
