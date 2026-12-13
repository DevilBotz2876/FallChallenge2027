package frc.robot.commands.common.telescope;
import java.util.function.DoubleSupplier;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.subsystems.interfaces.Telescope.TelescopeSettings;
import frc.robot.subsystems.interfaces.Telescope;


public class TelescopeCommand extends Command {
    
    Telescope telescope;
  DoubleSupplier speed;
  double targetPosition;
  TelescopeSettings settings;

  public TelescopeCommand(Telescope telescope, DoubleSupplier speed) {
    this.telescope = telescope;
    this.speed = speed;
    this.targetPosition = telescope.getCurrentLength();
    this.settings = telescope.getSettings();
    addRequirements((SubsystemBase) telescope);
  }

  @Override
    public void initialize() {
        targetPosition = telescope.getCurrentLength();
    }

  @Override
  public void execute() {
  double currentSpeed = speed.getAsDouble();
  if(currentSpeed != 0) {
   targetPosition += currentSpeed * telescope.getSettings().maxVelocityInMetersPerSecond;
    targetPosition = MathUtil.clamp(targetPosition, settings.minLengthInMeters, settings.maxLengthInMeters);
    telescope.setTargetLength(targetPosition);
  }
  }
    
}


