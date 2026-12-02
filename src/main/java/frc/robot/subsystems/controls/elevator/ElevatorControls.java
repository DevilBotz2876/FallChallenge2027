package frc.robot.subsystems.controls.elevator;

import java.lang.ModuleLayer.Controller;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.subsystems.interfaces.Elevator;

public class ElevatorControls {
    public static void setupController(Elevator elevator, Controller obj) {
        SubsystemBase elevatorSubsystem = (SubsystemBase) elevator;
        elevatorSubsystem.setDefaultCommand(
            new ElevatorToPosition(
                elevator,
                () -> 1));
    }
}
