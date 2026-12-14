package frc.robot.subsystems.controls.telescope;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.commands.common.telescope.TelescopeCommand;
import frc.robot.commands.common.telescope.TelescopeToPosition;
import frc.robot.commands.common.motor.MotorAutoResetEncoderCommand;
import frc.robot.commands.common.motor.MotorAutoResetEncoderCommand.MotorAutoResetEncoderSettings;
import frc.robot.subsystems.interfaces.Telescope;
import frc.robot.subsystems.interfaces.Motor;

public class TelescopeControls {
  public static class Constants {
    public static MotorAutoResetEncoderSettings autoZeroSettings =
        new MotorAutoResetEncoderSettings();
  }

  // UP POV = Up elevator
  // DOWN POV = Down elevator
  public static void setupController(Telescope telescope, CommandXboxController controller) {
    SubsystemBase subsystem = (SubsystemBase) telescope;
    subsystem.setDefaultCommand(
        // Override controller if new setupController. need to be fixed
        // new MotorBringUpCommand(
        // (Motor) telescope,
        new TelescopeCommand(
            telescope,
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
        new MotorAutoResetEncoderCommand((Motor) telescope, Constants.autoZeroSettings);
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Auto Calibrate Telescope", autoCalibrateCommand);

    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Telescope To 0.1m\"",
        new TelescopeToPosition(telescope, () -> 0.10));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Telescope To 0.2m\"",
        new TelescopeToPosition(telescope, () -> 0.20));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Telescope To 0.4m\"",
        new TelescopeToPosition(telescope, () -> 0.40));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Telescope To 0.6m\"",
        new TelescopeToPosition(telescope, () -> 0.60));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Telescope To 0.8m\"",
        new TelescopeToPosition(telescope, () -> 0.80));
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Telescope To 1.0m\"",
        new TelescopeToPosition(telescope, () -> 1.00));

    SmartDashboard.putNumber(
        subsystem.getName() + "/Commands/Move To Position/Target", telescope.getCurrentLength());
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Move To Position/Move",
        new TelescopeToPosition(
            telescope,
            () ->
                SmartDashboard.getNumber(
                    subsystem.getName() + "/Commands/Move To Position/Target",
                    telescope.getCurrentLength())));
  }
}
