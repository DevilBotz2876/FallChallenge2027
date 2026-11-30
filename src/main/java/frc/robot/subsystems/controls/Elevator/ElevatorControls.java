package frc.robot.subsystems.controls.Elevator;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.subsystems.interfaces.Elevator;

public class ElevatorControls {
    public static void setupController(Elevator motor, CommandXboxController controller){
        SubsystemBase motorSubsystem = (SubsystemBase) motor;
        motorSubsystem.setDefaultCommand(
            new ElevatorCommand(
                motor,
                () -> {
                    if (controller.onYPressed()) {
                        return 1.0;
                    }
                    return 0.0;
                }
            )
        );
    } 
}