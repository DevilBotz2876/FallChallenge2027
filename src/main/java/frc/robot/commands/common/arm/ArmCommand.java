package frc.robot.commands.common.arm;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Subsystem;
import frc.robot.subsystems.interfaces.Arm;

import java.util.function.DoubleSupplier;

import frc.robot.subsystems.interfaces.Arm;

import edu.wpi.first.wpilibj2.command.Command;

public class ArmCommand extends Command {
Arm arm;
  DoubleSupplier speed;
  double targetAngle;

  /**
   * Sets a arm to it's current angle and increments by a speed * the arm max
   * velocity / 50 each cycle. This command does not end without being interrupted.
   *
   * @param arm
   * @param speed A double between -1 and 1
   */
  public ArmCommand(Arm arm, DoubleSupplier speed) {
    this.arm = arm;
    this.speed = speed;

    addRequirements((Subsystem) arm);
  }

  @Override
  public void initialize() {
    targetAngle = arm.getCurrentAngle();
  }

  @Override
  public void execute() {
    double currentSpeed = speed.getAsDouble();

    if (0 != currentSpeed) {
      targetAngle += currentSpeed * arm.getSettings().maxVelocityInRadiansPerSecond / 50;
      targetAngle =
          MathUtil.clamp(
              targetAngle,
              arm.getSettings().minAngleInDegrees,
              arm.getSettings().maxAngleInDegrees);
      arm.setTargetAngle(targetAngle);
    }
  }
}
