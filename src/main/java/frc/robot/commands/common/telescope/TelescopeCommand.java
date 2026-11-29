package frc.robot.commands.common.telescope;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Subsystem;
import frc.robot.subsystems.interfaces.Telescope;
import java.util.function.DoubleSupplier;

public class TelescopeCommand extends Command {
  Telescope telescope;
  DoubleSupplier speed;
  double targetLength;

  /** Sets the length of the telescope in inches */
  public TelescopeCommand(Telescope telescope, DoubleSupplier speed) {
    this.telescope = telescope;
    this.speed = speed;
    addRequirements((Subsystem) telescope);
  }

  @Override
  public void initialize() {
    targetLength = telescope.getCurrentLength();
  }  

  @Override
  public void execute() {
    double currentSpeed = speed.getAsDouble();
    if (currentSpeed != 0) {
        targetLength += currentSpeed * telescope.getSettings().maxLengthInInches / 50;
        targetLength = MathUtil.clamp(targetLength, telescope.getSettings().minLengthInInches, telescope.getSettings().maxLengthInInches);
        telescope.setTargetLength(targetLength);
    }
  }
}