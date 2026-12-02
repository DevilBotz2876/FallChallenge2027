package frc.robot.commands.common.arm;

import java.util.function.DoubleSupplier;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Subsystem;
import frc.robot.subsystems.interfaces.Arm;

public class ArmToPosition extends Command {

    Arm arm;
    DoubleSupplier positionDegree;
    double targetPosition;
    public ArmToPosition(Arm arm, DoubleSupplier positionDegree) {
        this.arm = arm;
        this.positionDegree = positionDegree;
        addRequirements((Subsystem) arm);
        targetPosition = positionDegree.getAsDouble();
        arm.setTargetAngle(targetPosition);
    }
  
    @Override
    public void execute() {
        //needs to be impelemented
    }

    @Override 
    public boolean isFinished() {
        return arm.isAtSetpoint();
    }
    
}
