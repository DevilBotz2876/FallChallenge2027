package frc.robot.commands.common.telescope;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;
import frc.robot.subsystems.interfaces.Telescope;
import java.util.function.DoubleSupplier;

public class TelescopeToPosition extends Command {
  Telescope telescope;
  DoubleSupplier positionDegrees;
  double targetPositionMeters;

  /** Sets position of a telescope in meters. */
  public TelescopeToPosition(Telescope telescope, DoubleSupplier positionMeters) {
    this.telescope = telescope;
    this.positionDegrees = positionMeters;

    addRequirements((SubsystemBase) telescope);
  }

  @Override
  public void initialize() {
    targetPositionMeters = positionDegrees.getAsDouble();

    if (Constants.debugCommands) {
      System.out.println(
          "START: " + this.getClass().getSimpleName() + " position: " + targetPositionMeters);
    }

    telescope.setTargetLength(targetPositionMeters);
  }

  @Override
  public void execute() {}

  @Override
  public boolean isFinished() {
    return telescope.isAtSetpoint();
  }

  @Override
  public void end(boolean interrupted) {
    if (interrupted) {
      System.err.println("INTERRUPTED: " + this.getClass().getSimpleName());
    }

    if (Constants.debugCommands) {
      System.out.println("  END: " + this.getClass().getSimpleName());
    }
  }
}
