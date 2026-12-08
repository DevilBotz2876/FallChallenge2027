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
import frc.robot.subsystems.interfaces.Telescope;
import org.littletonrobotics.junction.Logger;

public class TelescopeMotorSubsystem extends MotorSubsystem implements Telescope{
    private final TelescopeSettings settings;
    private double targetLengthMeters = 0;
    private double targetLengthRad = 0;

    /* 2D Simulation*/
    private final Mechanism2d mech2d;
    private final MechanismLigament2d telescopeSegment;

    private TrapezoidProfile.Constraints motionProfileConstraintsMeters = new Constraints(0, 0);
    public TelescopeMotorSubsystem(MotorIO io, String name, TelescopeSettings settings) {
        super(io, "Telescope[" + name + "]");
        this.settings = settings;

        resetEncoder(io.normalizePositionToRad(settings.startingLengthInMeters));
        setMotionProfileConstraintsMeters(
            new Constraints(
                settings.maxVelocityInMetersPerSecond,
                settings.maxAccelerationInMetersPerSecondSquared));

        double sim2dSize = settings.maxLengthInMeters * 64;
        mech2d = new Mechanism2d(sim2dSize, sim2dSize);

        MechanismRoot2d telescopeBaseRoot = mech2d.getRoot(getName() + "Base Root", sim2dSize / 2, 0);
            
        telescopeBaseRoot.append(
            new MechanismLigament2d(
                getName() + "Base",
                Math.max(2, settings.minLengthInMeters * 64), 90, sim2dSize / 4,
                new Color8Bit(Color.kOrange)));

        MechanismRoot2d telescopeSegmentRoot = 
            mech2d.getRoot(getName() + "Segment Root", sim2dSize / 2, settings.minLengthInMeters * 64);
        telescopeSegment =
            telescopeSegmentRoot.append(
                new MechanismLigament2d(
                    getName() + "Segment 0", Math.max(2, settings.minLengthInMeters * 64),
                    90,
                    sim2dSize / 8,
                    settings.color));
        SmartDashboard.putData(getName() + "/2D Simulation", mech2d);       
    }

    @Override
    public void periodic() {
        if (motionProfileEnabled) {
            io.setPosition(nextState.position, settings.feedforward.calculate(nextState.velocity));

            Logger.recordOutput(getName() + "/targetMotionProfiledLengthRad", nextState.position);
            Logger.recordOutput(
                getName() + "/targetMotionProfiledLengthMeters",
                io.normalizePositionToMeters(nextState.position));
            Logger.recordOutput(getName() + "/targetMotionProfiledVelocityRadPerSec", nextState.velocity);
            Logger.recordOutput(
                getName() + "/targetMotionProfiledVelocityMetersPerSec",
                io.normalizePositionToMeters(nextState.velocity));
            
            nextState = motionProfile.calculate(0.02, nextState, targetState);
        }

        super.periodic();
        Logger.recordOutput(getName() + "/targetLengthMeters", targetLengthMeters);
        Logger.recordOutput(getName() + "/targetLengthRad", targetLengthRad);
    }

    @Override
    public TelescopeSettings getSettings() {
        return settings;
    }

    @Override
    public double getCurrentLength() {
        return inputs.positionMeters;
    }

    @Override
    public void setTargetLength(double meters) {
        this.targetLengthMeters = meters;
        this.targetLengthRad = io.normalizePositionToRad(this.targetLengthMeters);

        targetState = new State(this.targetLengthRad, 0);
        if (0 == nextState.velocity) {
            nextState = 
                motionProfile.calculate(
                    0.02, new State(inputs.positionRad, inputs.velocityRadPerSec), targetState);
        }
        motionProfileEnabled = true;
    }

    @Override
    public double getTargetLength() {
        return this.targetLengthMeters;
    }

    @Override
    public boolean isAtMaxLimit() {
        return (getTargetLength() >= settings.maxLengthInMeters);
    }

    @Override
    public boolean isAtSetpoint() {
        return (Math.abs(getCurrentLength() -  this.targetLengthMeters)
        <= settings.targetLengthToleranceInMeters);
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
        if (motionProfileConstraintsMeters.maxVelocity !=velocityDegreesPerSec)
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

    @Override
    public double getCurrentVelocity() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getCurrentVelocity'");
    }
}