package frc.robot.commands.common.telescope;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.subsystems.interfaces.Telescope;
import frc.robot.Constants;
import java.util.function.DoubleSupplier;


public class TelescopeToPosition extends Command {
    Telescope telescope;
    double targetPosition;
    public TelescopeToPosition(Telescope telescope, DoubleSupplier targetPosition) {
        this.telescope = telescope;
        this.targetPosition = targetPosition.getAsDouble();
        addRequirements((SubsystemBase) telescope);
        telescope.setTargetLength(this.targetPosition);
    }
  @Override
  public void initialize() {
    telescope.setTargetLength(this.targetPosition);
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
