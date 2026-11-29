package frc.robot.commands.common.elevator;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Subsystem;
import frc.robot.subsystems.interfaces.Elevator;
import java.util.function.DoubleSupplier;

public class ElevatorCommand extends Command {
  Elevator elevator;
  DoubleSupplier speed;
  double targetHeight;

  /** Sets the height of the elevator in inches */
  public ElevatorCommand(Elevator elevator, DoubleSupplier speed) {
    this.elevator = elevator;
    this.speed = speed;
    addRequirements((Subsystem) elevator);
  }

  @Override
  public void initialize() {
    targetHeight = elevator.getCurrentHeight();
  }  

  @Override
  public void execute() {
    double currentSpeed = speed.getAsDouble();
    if (currentSpeed != 0) {
        targetHeight += currentSpeed * elevator.getSettings().maxHeightInInches / 50;
        targetHeight = MathUtil.clamp(targetHeight, elevator.getSettings().minHeightInInches, elevator.getSettings().maxHeightInInches);
        elevator.setTargetHeight(targetHeight);
    }
  }
}