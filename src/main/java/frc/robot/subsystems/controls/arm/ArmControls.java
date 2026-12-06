package frc.robot.subsystems.controls.arm;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.commands.common.arm.ArmCommand;
import frc.robot.commands.common.arm.ArmToPosition;
import frc.robot.commands.common.motor.MotorAutoResetEncoderCommand;
import frc.robot.commands.common.motor.MotorAutoResetEncoderCommand.MotorAutoResetEncoderSettings;
import frc.robot.subsystems.interfaces.Arm;
import frc.robot.subsystems.interfaces.Motor;

public class ArmControls {
  public static class Constants {
    public static MotorAutoResetEncoderSettings autoZeroSettings =
        new MotorAutoResetEncoderSettings();
  }

  // RIGHT BUMPER = Up arm
  // LEFT BUMPER = Down arm
  public static void setupController(Arm arm, CommandXboxController controller) {
    SubsystemBase subsystem = (SubsystemBase) arm;
    subsystem.setDefaultCommand(
        new ArmCommand(
            arm,
            () -> {
              if (controller.rightBumper().getAsBoolean()) {
                return 0.1;
              } else if (controller.leftBumper().getAsBoolean()) {
                return -0.1;
              }
              return 0.0;
            }));

    /* Add Auto Zero */
    Command autoCalibrateCommand =
        new MotorAutoResetEncoderCommand((Motor) arm, Constants.autoZeroSettings);
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Auto Calibrate Arm", autoCalibrateCommand);

    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Arm To 0 deg", new ArmToPosition(arm, () -> 0));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Arm To 45 deg", new ArmToPosition(arm, () -> 45));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Arm To 90 deg", new ArmToPosition(arm, () -> 90));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Arm To 135 deg", new ArmToPosition(arm, () -> 135));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Arm To 180 deg", new ArmToPosition(arm, () -> 180));

    SmartDashboard.putNumber(
        subsystem.getName() + "/Commands/Move To Position/Target", arm.getCurrentAngle());
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Move To Position/Move",
        new ArmToPosition(
            arm,
            () ->
                SmartDashboard.getNumber(
                    subsystem.getName() + "/Commands/Move To Position/Target",
                    arm.getCurrentAngle())));
  }
}