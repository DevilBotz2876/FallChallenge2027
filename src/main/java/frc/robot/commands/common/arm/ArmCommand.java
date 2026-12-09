package frc.robot.commands.common.arm;

import java.util.function.DoubleSupplier;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.subsystems.interfaces.Arm;
import frc.robot.subsystems.interfaces.Arm.ArmSettings;

public class ArmCommand extends Command {
  Arm arm;
  DoubleSupplier speed;
  double targetAngle;
  ArmSettings settings;

  public ArmCommand(Arm arm, DoubleSupplier speed, double targetAngle) {
    this.arm = arm;
    this.speed = speed;
    this.targetAngle = arm.getCurrentAngle();
    this.settings = arm.getSettings();
    addRequirements((SubsystemBase) arm);
  }

  @Override
  public void execute() {
  double currentSpeed = speed.getAsDouble();
  if(currentSpeed != 0) {
   targetAngle += currentSpeed * settings.maxAngleInRadians;
    targetAngle = MathUtil.clamp(targetAngle, settings.minAngleInRadians, settings.maxAngleInRadians);
    arm.setTargetAngle(targetAngle);
  }
  }
    
}
