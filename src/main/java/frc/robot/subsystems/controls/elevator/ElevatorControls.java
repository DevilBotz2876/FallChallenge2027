package frc.robot.subsystems.controls.elevator;

import frc.robot.commands.common.elevator.ElevatorToPosition;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.commands.common.elevator.ElevatorCommand;
import frc.robot.subsystems.interfaces.Elevator;
import edu.wpi.first.wpilibj2.command.Command;

public class ElevatorControls {
    public static void setupController(Elevator motor, CommandXboxController controller) {
        SubsystemBase motorSubsystem = (SubsystemBase) motor;
        motorSubsystem.setDefaultCommand(new ElevatorCommand(motor, () -> {
            if (controller.rightBumper().getAsBoolean()) {
                return 1.0;
            }
            else if (controller.leftBumper().getAsBoolean()) {
                return -1.0;
            }
            return 0.0;
        }));

        Command goTo1m = new ElevatorToPosition(motor, () -> 1);
    }
}

