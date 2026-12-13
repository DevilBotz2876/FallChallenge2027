package frc.robot.commands.common.arm;

import java.util.function.DoubleSupplier;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Subsystem;
import frc.robot.subsystems.interfaces.Arm;
import frc.robot.Constants;

public class ArmToPosition extends Command {

    Arm arm;
    DoubleSupplier positionDegree;
    double targetPositionDegrees;
    public ArmToPosition(Arm arm, DoubleSupplier positionDegree) {
        this.arm = arm;
        this.positionDegree = positionDegree;
        addRequirements((Subsystem) arm);
        targetPositionDegrees = positionDegree.getAsDouble();
        arm.setTargetAngle(targetPositionDegrees);
    }
  @Override
  public void initialize() {
    targetPositionDegrees = positionDegree.getAsDouble();

    if (Constants.debugCommands) {
      System.out.println(
          "START: " + this.getClass().getSimpleName() + " position: " + targetPositionDegrees);
    }

    arm.setTargetAngle(targetPositionDegrees);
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

    if (Constants.debugCommands) {
      System.out.println("  END: " + this.getClass().getSimpleName());
    }
  
    
}
}