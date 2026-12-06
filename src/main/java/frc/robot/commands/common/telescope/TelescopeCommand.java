package frc.robot.commands.common.telescope;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Subsystem;
import frc.robot.subsystems.interfaces.Telescope;
import java.util.function.DoubleSupplier;

public class TelescopeCommand extends Command {
  Telescope telescope;
  DoubleSupplier speed;
  double targetPosition;

  /**
   * Sets a telescope to its current length in meters and increments by speed * the telescope's max
   * velocity / 50 each cycle. This command does not end without being interrupted.
   *
   * @param telescope
   * @param speed A double between -1 and 1
   */
  public TelescopeCommand(Telescope telescope, DoubleSupplier speed) {
    this.telescope = telescope;
    this.speed = speed;

    addRequirements((Subsystem) telescope);
  }

  @Override
  public void initialize() {
    targetPosition = telescope.getCurrentLength();
  }

  @Override
  public void execute() {
    double currentSpeed = speed.getAsDouble();

    if (0 != currentSpeed) {
      targetPosition += currentSpeed * telescope.getSettings().maxVelocityInMetersPerSecond / 50;
      targetPosition =
          MathUtil.clamp(
              targetPosition,
              telescope.getSettings().minLengthInMeters,
              telescope.getSettings().maxLengthInMeters);

      telescope.setTargetLength(targetPosition);
    }
  }

  
}