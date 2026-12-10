package frc.robot.subsystems.implementations.motor;

import org.littletonrobotics.junction.Logger;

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
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.io.interfaces.MotorIO;
import frc.robot.subsystems.interfaces.Arm;
import frc.robot.subsystems.interfaces.Elevator.ElevatorSettings;

public class ArmMotorSubsystem extends MotorSubsystem implements Arm {
private final ArmSettings settings;
  private double targetAngleDegrees = 0;
  private double targetAngleRad = 0;
  private MechanismLigament2d armBaseRoot;

  private final Mechanism2d mech2d;
private TrapezoidProfile.Constraints motionProfileConstraintsMeters = new Constraints(0, 0);
 
public ArmMotorSubsystem(MotorIO io, String name, ArmSettings settings) {
    super(io, "Arm[" + name + "]");
    this.settings = settings;

    resetEncoder(io.normalizePositionToRad(settings.startingAngleInDegrees));
    setMotionProfileConstraintsRad(
        new Constraints(
            settings.maxVelocityInRadiansPerSecond,
            settings.maxAccelerationInRadiansPerSecondSquared));

     double sim2dSize = 20;
    mech2d = new Mechanism2d(sim2dSize, sim2dSize);

    // MechanismRoot2d armBaseRoot = mech2d.getRoot(getName() + "Base Root", sim2dSize / 2, 0);

     armBaseRoot = mech2d.getRoot(getName() + "Base Root", sim2dSize / 2, 0).append(
        new MechanismLigament2d(
            getName() + "Base",
            sim2dSize / 4,
            0,
            sim2dSize / 10,
            new Color8Bit(Color.kOrange)));
    
     /* add if need be (swap all to arm-related names + arm-related settings*/       
    //     MechanismRoot2d elevatorSegmentRoot =
    //     mech2d.getRoot(getName() + "Segment Root", sim2dSize / 2, settings.minHeightInMeters * 64);
    // elevatorSegment =
    //     elevatorSegmentRoot.append(
    //         new MechanismLigament2d(
    //             getName() + "Segment 0",
    //             Math.max(2, settings.minHeightInMeters * 64),
    //             90,
    //             sim2dSize / 8,
    //             settings.color));
    SmartDashboard.putData(getName() + "/2D Simulation", mech2d);
 }

   @Override
  public void periodic() {
    if (motionProfileEnabled) {
      io.setPosition(nextState.position, settings.feedforward.calculate(nextState.position, nextState.velocity));

      Logger.recordOutput(getName() + "/targetMotionProfiledHeightRad", nextState.position);
      Logger.recordOutput(
          getName() + "/targetMotionProfiledHeightMeters",
          io.normalizePositionToMeters(nextState.position));
      Logger.recordOutput(getName() + "/targetMotionProfiledVelocityRadPerSec", nextState.velocity);
      Logger.recordOutput(
          getName() + "/targetMotionProfiledVelocityMetersPerSec",
          io.normalizePositionToMeters(nextState.velocity));

      nextState = motionProfile.calculate(0.02, nextState, targetState);
    }

    super.periodic();
    Logger.recordOutput(getName() + "/targetAngleDegrees", targetAngleDegrees);
    Logger.recordOutput(getName() + "/targetAngleRad", targetAngleRad);
    armBaseRoot.setAngle(inputs.positionRad);
}

    @Override
    public double getCurrentAngle() {
       return inputs.positionDegrees;
    }

    @Override
    public void setTargetAngle(double angle) {
        this.targetAngleDegrees = angle;
        this.targetAngleRad = (angle * Math.PI)/180;
        targetState = new State(this.targetAngleRad, 0);
        if (0 == nextState.velocity){
            nextState = 
            motionProfile.calculate(0.02, new State(inputs.positionRad, inputs.velocityRadPerSec), targetState);
        }
        motionProfileEnabled = true;
    }

    @Override
    public double getTargetAngle() {
    return this.targetAngleDegrees;
    }

    @Override
    public boolean isAtSetpoint() {
        return (Math.abs(getCurrentAngle() - this.targetAngleDegrees)
        <= settings.targetAngleToleranceInDegrees);
    }

    @Override
    public double getCurrentVelocity() {
        return inputs.velocityRadPerSec;
    }

    @Override
    public ArmSettings getSettings() {
        return settings;
    }

    @Override
    public boolean isAtMaxLimit() {
        return (inputs.positionDegrees >= settings.maxAngleInDegrees);
    }

    @Override
    public boolean isAtMinLimit() {
         return (inputs.positionDegrees <= settings.minAngleInDegrees);
    }
@Override
  public void initSendable(SendableBuilder builder) {
    super.initSendable(builder);
    builder.addDoubleProperty(
        "motionProfile/maxVelocity (meters per sec)", this::getMaxVelocity, this::setMaxVelocity);
    builder.addDoubleProperty(
        "motionProfile/maxAcceleration (meters per sec^2)",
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
    if (null != motionProfileConstraintsMeters) {
      return motionProfileConstraintsMeters.maxVelocity;
    } else {
      return 0;
    }
  }

  private void setMaxVelocity(double velocityDegreesPerSec) {
    if (motionProfileConstraintsMeters.maxVelocity != velocityDegreesPerSec)
      setMotionProfileConstraintsMeters(
          new Constraints(velocityDegreesPerSec, motionProfileConstraintsMeters.maxAcceleration));
  }

  private double getMaxAcceleration() {
    if (null != motionProfileConstraintsMeters) {
      return motionProfileConstraintsMeters.maxAcceleration;
    } else {
      return 0;
    }
  }

  private void setMaxAcceleration(double accelerationDegreesPerSecSquared) {
    if (motionProfileConstraintsMeters.maxAcceleration != accelerationDegreesPerSecSquared)
      setMotionProfileConstraintsMeters(
          new Constraints(
              motionProfileConstraintsMeters.maxVelocity, accelerationDegreesPerSecSquared));
  }

  private void setMotionProfileConstraintsMeters(Constraints motionProfileConstraintsDegrees) {
    this.motionProfileConstraintsMeters = motionProfileConstraintsDegrees;
    setMotionProfileConstraintsRad(
        new Constraints(
            io.normalizePositionToRad(motionProfileConstraintsDegrees.maxVelocity),
            io.normalizePositionToRad(motionProfileConstraintsDegrees.maxAcceleration)));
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