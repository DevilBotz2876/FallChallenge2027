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

  // UP POV = Up elevator
  // DOWN POV = Down elevator
  public static void setupController(Arm arm, CommandXboxController controller) {
    SubsystemBase subsystem = (SubsystemBase) arm;
    subsystem.setDefaultCommand(
        // Override controller if new setupController. need to be fixed
        // new MotorBringUpCommand(
        // (Motor) elevator,
        new ArmCommand(
            arm,
            () -> {
              if (controller.pov(0).getAsBoolean()) {
                return 0.1;
              } else if (controller.pov(180).getAsBoolean()) {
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
        subsystem.getName() + "/Commands/Elevator To -60 deg\"",
        new ArmToPosition(arm, () -> -60));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Elevator To -30 deg\"",
        new ArmToPosition(arm, () -> -30));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Elevator To 0 deg\"",
        new ArmToPosition(arm, () -> 0));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Elevator To 30 deg\"",
        new ArmToPosition(arm, () -> 30));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Elevator To 60 deg\"",
        new ArmToPosition(arm, () -> 60));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Elevator To 90 deg\"",
        new ArmToPosition(arm, () -> 90));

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
