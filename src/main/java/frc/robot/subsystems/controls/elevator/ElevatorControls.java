package frc.robot.subsystems.controls.elevator;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.commands.common.elevator.ElevatorCommand;
import frc.robot.commands.common.elevator.ElevatorToPosition;
import frc.robot.subsystems.interfaces.Elevator;

public class ElevatorControls {

    public static void setupController(Elevator motor, CommandXboxController controller ) {
        SubsystemBase motorSubsystem = (SubsystemBase) motor;
        /*
        for the motorSubsystem.setDefaultCommand, I was unsure of what to put within the lamda function,
        so I just mirrored the code I saw in the FlywheelControls.java file
        */
        motorSubsystem.setDefaultCommand(new ElevatorCommand(motor, () -> {
            if (controller.rightBumper().getAsBoolean()) {
                return 1.0;
              } else if (controller.leftBumper().getAsBoolean()) {
                return -1.0;
              }
              return 0.0;
            }
         )
         );

        Command goTo1m = new ElevatorToPosition(motor, ()->1); //lwk not sure if this is right
    }
}