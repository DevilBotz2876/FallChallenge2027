package frc.robot.subsystems.controls.Arm;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.commands.common.arm.ArmCommand;
import frc.robot.commands.common.arm.ArmToPosition;
import frc.robot.commands.common.elevator.ElevatorCommand;
import frc.robot.commands.common.elevator.ElevatorToPosition;
import frc.robot.commands.common.motor.MotorAutoResetEncoderCommand;
import frc.robot.commands.common.motor.MotorAutoResetEncoderCommand.MotorAutoResetEncoderSettings;
import frc.robot.subsystems.interfaces.Arm;
import frc.robot.subsystems.interfaces.Elevator;
import frc.robot.subsystems.interfaces.Motor;

public class ArmControls {
  public static class Constants {
    public static MotorAutoResetEncoderSettings autoZeroSettings =
        new MotorAutoResetEncoderSettings();
  }

  // UP POV = Up elevator
  // DOWN POV = Down elevator
  public static void setupController(Arm Arm, CommandXboxController controller) {
    SubsystemBase subsystem = (SubsystemBase) Arm;
    subsystem.setDefaultCommand(
        // Override controller if new setupController. need to be fixed
        // new MotorBringUpCommand(
        // (Motor) elevator,
        new ArmCommand(
            Arm,
            () -> {
              if (controller.pov(90).getAsBoolean()) {
                System.out.println("VAMOS!!!");
                return  10.0;
              } else if (controller.pov(270).getAsBoolean()) {
                System.out.println("VAMOS!!!");
                return -10.0;
              }
              return 0.0;
            }));

    // /* Add Auto Zero */
    // Command autoCalibrateCommand =
    //     new MotorAutoResetEncoderCommand((Motor) Arm, Constants.autoZeroSettings);
    // SmartDashboard.putData(
    //     subsystem.getName() + "/Commands/Auto Calibrate Elevator", autoCalibrateCommand);

    // SmartDashboard.putData(
    //     subsystem.getName() + "/Commands/Elevator To 0.3m\"",
    //     new ArmToPosition(Arm, () -> 0.30));
    // SmartDashboard.putData(
    //     subsystem.getName() + "/Commands/Elevator To 0.6m\"",
    //     new ArmToPosition(Arm, () -> 0.60));
    // SmartDashboard.putData(
    //     subsystem.getName() + "/Commands/Elevator To 0.8m\"",
    //     new ArmToPosition(Arm, () -> 0.80));
    // SmartDashboard.putData(
    //     subsystem.getName() + "/Commands/Elevator To 1.0m\"",
    //     new ArmToPosition(Arm, () -> 1.0));
    // SmartDashboard.putData(
    //     subsystem.getName() + "/Commands/Elevator To 1.2m\"",
    //     new ArmToPosition(Arm, () -> 1.2));
    // SmartDashboard.putData(
    //     subsystem.getName() + "/Commands/Elevator To 1.4m\"",
    //     new ArmToPosition(Arm, () -> 1.4));

    SmartDashboard.putNumber(
        subsystem.getName() + "/Commands/Move To Angle/Target", Arm.getCurrentAngle());
    SmartDashboard.putData(
        subsystem.getName() + "/Commands/Move To Angle/Move",
        new ArmToPosition(
            Arm,
            () ->
                SmartDashboard.getNumber(
                    subsystem.getName() + "/Commands/Move To Position/Target",
                    Arm.getCurrentAngle())));
  }
}

