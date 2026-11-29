package frc.robot.subsystems.controls.elevator;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.commands.common.flywheel.ElevatorCommand;
import frc.robot.commands.common.flywheel.ElevatorToPosition;
import frc.robot.subsystems.interfaces.Elevator;

public class ElevatorControls {

   public static void setupController(Elevator elevator, CommandXboxController controller) {
    SubsystemBase subsytem = (SubsystemBase) elevator;
    subsystem.setDefaultCommand(
        new ElevatorCommand(
            elevator, 
            () -> {
                if(controller.pov(0).getAsBoolean()) {
                   return 1.0;
                } 
                else if (controller.pov(180).getAsBoolean()) {
                    return -1.0;
                }
                return 0.0;
            }
        )
    )

    Command goTo1m = new ElevatorToPosition(elevator, () -> 1);

    //onTrue
   } 
}