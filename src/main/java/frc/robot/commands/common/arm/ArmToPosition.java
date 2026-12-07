package frc.robot.commands.common.arm;

import java.util.function.DoubleSupplier;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Subsystem;
import frc.robot.subsystems.interfaces.Arm;

public class ArmToPosition extends Command {
public Arm arm;
public DoubleSupplier targetAngle;

  /** Sets position of a arm in degrees. */
  public ArmToPosition(Arm arm, DoubleSupplier targetAngle) {
    this.arm = arm;
    this.targetAngle = targetAngle;

    addRequirements((Subsystem) arm);
  }

  @Override
  public void initialize() {
    arm.setTargetAngle(targetAngle.getAsDouble());
  }
  
  @Override
  public void execute() {}

  @Override
  public boolean isFinished() {
    return arm.isAtSetpoint();
  }

  @Override
  public void end(boolean interrupted) {
    if (interrupted) {
      System.err.println("INTERRUPTED: " + this.getClass().getSimpleName());
    }
  }
}
