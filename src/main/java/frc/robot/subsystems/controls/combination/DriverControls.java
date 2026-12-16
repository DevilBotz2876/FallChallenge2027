package frc.robot.subsystems.controls.combination;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj.smartdashboard.Field2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.ParallelCommandGroup;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.WaitCommand;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.commands.common.drive.DriveCommand;
import frc.robot.commands.common.flywheel.FlywheelToVelocity;
import frc.robot.commands.common.motor.MotorPitCommand;
import frc.robot.commands.common.motor.MotorRunVoltageCommand;
import frc.robot.subsystems.implementations.drive.DriveSwerveCTRE;
import frc.robot.subsystems.interfaces.Arm;
import frc.robot.subsystems.interfaces.Elevator;
import frc.robot.subsystems.interfaces.Drive;
import frc.robot.subsystems.interfaces.Flywheel;
import frc.robot.subsystems.interfaces.Motor;
import java.util.Optional;
import java.util.Properties;

public class DriverControls {
  public static class DriverControlsSettings {
    // launch
    public double shooterCurrentLaunchRPM;
    public double shooterOutpostLaunchRPM;
    public double shooterTrenchLaunchRPM;
    public double shooterDepotLaunchRPM;
    public double shooterAgainstHubLaunchRPM;
    public double shooterPassRPM;
    public double indexerLaunchRPM;
    public double conveyorLaunchRPM;
    public double indexerOutpostLaunchRPM;
    public double conveyorOutpostLaunchRPM;

    // intake
    public double intakeRPM;
    public double intakeReverseRPM;
    public double conveyorReverseRPM;
    public double intakeArmVolts;
    public double intakeArmWhileInakingVolts;
    public double intakeDriveSpeed;

    /**
     * Creates a DriverControlsSettings and sets the varibles to equal the matching property value.
     *
     * @param properties The robot's proerties
     * @return DriverControlsSettings with values matching the Properties
     */
    public static DriverControlsSettings getDriverControlsSettings(Properties properties) {
      DriverControlsSettings settings = new DriverControlsSettings();
      settings.shooterCurrentLaunchRPM =
          Double.parseDouble(properties.getProperty("driverControls.shooterDefaultLaunchRPM"));
      settings.shooterOutpostLaunchRPM =
          Double.parseDouble(properties.getProperty("driverControls.shooterOutpostLaunchRPM"));
      settings.shooterTrenchLaunchRPM =
          Double.parseDouble(properties.getProperty("driverControls.shooterTrenchLaunchRPM"));
      settings.shooterAgainstHubLaunchRPM =
          Double.parseDouble(properties.getProperty("driverControls.shooterAgainstHubLaunchRPM"));
      settings.shooterDepotLaunchRPM =
          Double.parseDouble(properties.getProperty("driverControls.shooterDepotLaunchRPM"));
      settings.shooterPassRPM =
          Double.parseDouble(properties.getProperty("driverControls.shooterPassRPM"));

      settings.indexerLaunchRPM =
          Double.parseDouble(properties.getProperty("driverControls.indexerLaunchRPM"));
      settings.conveyorLaunchRPM =
          Double.parseDouble(properties.getProperty("driverControls.conveyorLaunchRPM"));

      settings.intakeRPM = Double.parseDouble(properties.getProperty("driverControls.intakeRPM"));
      settings.intakeReverseRPM =
          Double.parseDouble(properties.getProperty("driverControls.intakeReverseRPM"));
      settings.conveyorReverseRPM =
          Double.parseDouble(properties.getProperty("driverControls.conveyorReverseRPM"));
      settings.intakeArmVolts =
          Double.parseDouble(properties.getProperty("driverControls.intakeArmVolts"));
      settings.indexerOutpostLaunchRPM =
          Double.parseDouble(properties.getProperty("driverControls.indexerOutpostLaunchRPM"));
      settings.conveyorOutpostLaunchRPM =
          Double.parseDouble(properties.getProperty("driverControls.conveyorOutpostLaunchRPM"));
      settings.intakeDriveSpeed =
          Double.parseDouble(properties.getProperty("driverControls.intakeDriveSpeed"));
      settings.intakeArmWhileInakingVolts =
          Double.parseDouble(properties.getProperty("driverControls.intakeArmWhileInakingVolts"));
      return settings;
    }
  }

  public static class DefenseControlsSettings {
    public double xLinearSpeed = 3.5;
    public double aLinearSpeed = 1.0;
    public double bLinearSpeed = 2.0;
    public double yLinearSpeed = 4.58;
    public double xAngularSpeed = 0.75;
    public double aAngularSpeed = 0.25;
    public double bAngularSpeed = 0.50;
    public double yAngularSpeed = 1.00;

    public static DefenseControlsSettings getDefenseControlsSettings(Properties properties) {
      DefenseControlsSettings settings = new DefenseControlsSettings();
      settings.xLinearSpeed =
          Double.parseDouble(properties.getProperty("driverControls.xLinearSpeed"));
      settings.xAngularSpeed =
          Double.parseDouble(properties.getProperty("driverControls.xAngularSpeed"));
      settings.yAngularSpeed =
          Double.parseDouble(properties.getProperty("driverControls.yAngularSpeed"));
      settings.yLinearSpeed =
          Double.parseDouble(properties.getProperty("driverControls.yLinearSpeed"));
      settings.aAngularSpeed =
          Double.parseDouble(properties.getProperty("driverControls.aAngularSpeed"));
      settings.aLinearSpeed =
          Double.parseDouble(properties.getProperty("driverControls.aLinearSpeed"));
      settings.bAngularSpeed =
          Double.parseDouble(properties.getProperty("driverControls.bAngularSpeed"));
      settings.bLinearSpeed =
          Double.parseDouble(properties.getProperty("driverControls.bLinearSpeed"));
      return settings;
    }
  }

  public static void setupMainController(
      Drive drive,
      Elevator elevator,
      Arm arm,
      CommandXboxController controller,
      DriverControlsSettings settings) {

    Command stopElevator = new MotorRunVoltageCommand((Motor) elevator, () -> 0.0);
    Command elevatorVoltageMinus = new MotorRunVoltageCommand((Motor) elevator, () -> -1.0);
    Command elevatorVoltagePlus = new MotorRunVoltageCommand((Motor) elevator, () -> 1.0);

    Command stopArm = new MotorRunVoltageCommand((Motor) arm, () -> 0.0);
    Command armVoltageMinus = new MotorRunVoltageCommand((Motor) arm, () -> -1.0);
    Command armVoltagePlus = new MotorRunVoltageCommand((Motor) arm, () -> 1.0);


    controller.pov(90).whileTrue(elevatorVoltagePlus).onFalse(stopElevator);
    controller.pov(270).whileTrue(elevatorVoltageMinus).onFalse(stopElevator);

    controller.pov(90).whileTrue(armVoltagePlus).onFalse(stopArm);
    controller.pov(270).whileTrue(armVoltageMinus).onFalse(stopArm);


    // unclear if this works
    // Trigger launchShooterRPMChanged =
    //     new Trigger(
    //         () ->
    //             SmartDashboard.getNumber("Controls/launchShooterRPM", 0)
    //                 != settings.shooterCurrentLaunchRPM);

    // launchShooterRPMChanged.onTrue(
    //     new InstantCommand(
    //         () ->
    //             settings.shooterCurrentLaunchRPM =
    //                 SmartDashboard.getNumber("Controls/launchShooterRPM", 0)));

    // launchShooterRPMChanged
    //     .and(controller.rightTrigger())
    //     .onTrue(
    //         new InstantCommand(
    //             () -> {
    //               launchSequentialParallelSmartDashBoard.cancel();
    //               launchSequentialParallelSmartDashBoard.schedule();
    //             }));

    // set shooter speed
    // controller
    //     .y()
    //     .onTrue(
    //         new InstantCommand(
    //             () ->
    //                 SmartDashboard.putNumber(
    //                     "Controls/launchShooterRPM", settings.shooterOutpostLaunchRPM)));

    // controller
    //     .x()
    //     .onTrue(
    //         new InstantCommand(
    //             () ->
    //                 SmartDashboard.putNumber(
    //                     "Controls/launchShooterRPM", settings.shooterTrenchLaunchRPM)));


    // SmartDashboard.putNumber("Controls/intakeDriveSpeed", settings.intakeDriveSpeed);
    // Trigger intakeDriveSpeedchange =
    //     new Trigger(
    //         () ->
    //             SmartDashboard.getNumber("Controls/intakeDriveSpeed", settings.intakeDriveSpeed)
    //                 != settings.intakeDriveSpeed);
    // intakeDriveSpeedchange.onTrue(
    //     new InstantCommand(
    //         () ->
    //             settings.intakeDriveSpeed =
    //                 SmartDashboard.getNumber(
    //                     "Controls/intakeDriveSpeed", settings.intakeDriveSpeed)));
    // Command driveForintakeCommand =
    //     new DriveCommand(
    //         drive,
    //         () ->
    //             MathUtil.applyDeadband(
    //                     -controller.getLeftY() * (drive.isFieldOrientedDrive() ? 1 : -1), 0.05)
    //                 * settings.intakeDriveSpeed,
    //         () ->
    //             MathUtil.applyDeadband(
    //                     -controller.getLeftX() * (drive.isFieldOrientedDrive() ? 1 : -1), 0.05)
    //                 * settings.intakeDriveSpeed,
    //         () ->
    //             MathUtil.applyDeadband(-controller.getRightX(), 0.05) * settings.intakeDriveSpeed);
    // controller
    //     .leftTrigger()
    //     .onTrue(
    //         driveForintakeCommand.until(() -> controller.leftTrigger().negate().getAsBoolean()));

    controller
        .a()
        .onTrue(
            new InstantCommand(
                () -> {
                  ((DriveSwerveCTRE) drive).setDriveSpeedFactor(1);
                }));
    controller
        .b()
        .onTrue(
            new InstantCommand(
                () -> {
                  ((DriveSwerveCTRE) drive).setDriveSpeedFactor(.5);
                }));

    Field2d field = new Field2d();
    field.setRobotPose(drive.getPose());
    SmartDashboard.putData("Field", field);
  }

  public static void setupDefenseController(
      Drive drive, CommandXboxController controller, DefenseControlsSettings settings) {
    controller
        .x()
        .onTrue(
            new InstantCommand(
                () -> {
                  ((DriveSwerveCTRE) drive).setDriveSpeedFactor(1);
                }));
    controller
        .y()
        .onTrue(
            new InstantCommand(
                () -> {
                  ((DriveSwerveCTRE) drive).setDriveSpeedFactor(1.5);
                }));
    controller
        .a()
        .onTrue(
            new InstantCommand(
                () -> {
                  ((DriveSwerveCTRE) drive).setDriveSpeedFactor(.5);
                }));
    controller
        .b()
        .onTrue(
            new InstantCommand(
                () -> {
                  ((DriveSwerveCTRE) drive).setDriveSpeedFactor(.75);
                }));
  }

  public static void setupPitControls() {
    // SmartDashboard.putData("Pit/PDP", new PowerDistribution(1, ModuleType.kRev));
  }

  public static void setupFlywheelSmartDashboardControl(Flywheel flywheel) {
    SubsystemBase flywheelSubsystem = (SubsystemBase) flywheel;
    setupMotorSmartDashboardControl(flywheelSubsystem, (Motor) flywheel);
    setupSmartDashboardVoltageControl(flywheelSubsystem, (Motor) flywheel);
    setupSmartDashboardSpeedControl(flywheelSubsystem, flywheel);
  }

  public static void setupElevatorSmartDashboardControl(Elevator elevator) {
    SubsystemBase elevatorSubsystem = (SubsystemBase) elevator;
    setupMotorSmartDashboardControl(elevatorSubsystem, (Motor) elevator);
    setupSmartDashboardVoltageControl(elevatorSubsystem, (Motor) elevator);
  }

  public static void setupArmSmartDashboardControl(Arm arm) {
    SubsystemBase armSubsystem = (SubsystemBase) arm;
    setupMotorSmartDashboardControl(armSubsystem, (Motor) arm);
    setupSmartDashboardVoltageControl(armSubsystem, (Motor) arm);
  }

  private static void setupMotorSmartDashboardControl(SubsystemBase motorSubsystem, Motor motor) {
    SmartDashboard.putString("Selected Subsystems/Selected", "UNKNOWN");
    SmartDashboard.putData(
        "Selected Subsystems/Select " + motorSubsystem.getName(),
        new InstantCommand(
            () ->
                SmartDashboard.putString(
                    "Selected Subsystems/Selected", motorSubsystem.getName())));
  }

  private static void setupSmartDashboardVoltageControl(SubsystemBase motorSubsystem, Motor motor) {
    SmartDashboard.putData(
        motorSubsystem.getName() + "/Commands/Run at x Volts/Run -10.0 Volts",
        new MotorRunVoltageCommand((Motor) motor, () -> -10.0));
    SmartDashboard.putData(
        motorSubsystem.getName() + "/Commands/Run at x Volts/Run -7.5 Volts",
        new MotorRunVoltageCommand((Motor) motor, () -> -7.5));
    SmartDashboard.putData(
        motorSubsystem.getName() + "/Commands/Run at x Volts/Run -5 Volts",
        new MotorRunVoltageCommand((Motor) motor, () -> -5.0));
    SmartDashboard.putData(
        motorSubsystem.getName() + "/Commands/Run at x Volts/Run -2.5 Volts",
        new MotorRunVoltageCommand((Motor) motor, () -> -2.5));
    SmartDashboard.putData(
        motorSubsystem.getName() + "/Commands/Run at x Volts/Run 10.0 Volts",
        new MotorRunVoltageCommand((Motor) motor, () -> 10.0));
    SmartDashboard.putData(
        motorSubsystem.getName() + "/Commands/Run at x Volts/Run 7.5 Volts",
        new MotorRunVoltageCommand((Motor) motor, () -> 7.5));
    SmartDashboard.putData(
        motorSubsystem.getName() + "/Commands/Run at x Volts/Run 5 Volts",
        new MotorRunVoltageCommand((Motor) motor, () -> 5.0));
    SmartDashboard.putData(
        motorSubsystem.getName() + "/Commands/Run at x Volts/Run 2.5 Volts",
        new MotorRunVoltageCommand((Motor) motor, () -> 2.5));
    SmartDashboard.putData(
        motorSubsystem.getName() + "/Commands/Run at set Voltage",
        new MotorPitCommand((Motor) motor, motorSubsystem.getName() + "/Commands/Set Voltage"));
    SmartDashboard.putData(
        motorSubsystem.getName() + "/Commands/Run at x Volts/Run 0 Volts",
        new MotorRunVoltageCommand((Motor) motor, () -> 0));
  }

  private static void setupSmartDashboardSpeedControl(
      SubsystemBase flywheelSubsystem, Flywheel flywheel) {

    SmartDashboard.putNumber(flywheelSubsystem.getName() + "/Commands/Set Speed", 0.0);
    SmartDashboard.putData(
        flywheelSubsystem.getName() + "/Commands/Run at set RPM",
        new FlywheelToVelocity(
            flywheel,
            () ->
                SmartDashboard.getNumber(
                    flywheelSubsystem.getName() + "/Commands/Set Speed", 0.0)));
    SmartDashboard.putData(
        flywheelSubsystem.getName() + "/Commands/Run at x RPMs/Run -1000 RPM",
        new FlywheelToVelocity(flywheel, () -> -1000.0));
    SmartDashboard.putData(
        flywheelSubsystem.getName() + "/Commands/Run at x RPMs/Run -2000 RPM",
        new FlywheelToVelocity(flywheel, () -> -2000.0));
    SmartDashboard.putData(
        flywheelSubsystem.getName() + "/Commands/Run at x RPMs/Run -4000 RPM",
        new FlywheelToVelocity(flywheel, () -> -4000.0));
    SmartDashboard.putData(
        flywheelSubsystem.getName() + "/Commands/Run at x RPMs/Run -6000 RPM",
        new FlywheelToVelocity(flywheel, () -> -6000.0));
    SmartDashboard.putData(
        flywheelSubsystem.getName() + "/Commands/Run at x RPMs/Run 0 RPM",
        new FlywheelToVelocity(flywheel, () -> 0.0));
    SmartDashboard.putData(
        flywheelSubsystem.getName() + "/Commands/Run at x RPMs/Run 1000 RPM",
        new FlywheelToVelocity(flywheel, () -> 1000.0));
    SmartDashboard.putData(
        flywheelSubsystem.getName() + "/Commands/Run at x RPMs/Run 2000 RPM",
        new FlywheelToVelocity(flywheel, () -> 2000.0));
    SmartDashboard.putData(
        flywheelSubsystem.getName() + "/Commands/Run at x RPMs/Run 4000 RPM",
        new FlywheelToVelocity(flywheel, () -> 4000.0));
    SmartDashboard.putData(
        flywheelSubsystem.getName() + "/Commands/Run at x RPMs/Run 6000 RPM",
        new FlywheelToVelocity(flywheel, () -> 6000.0));
  }
}
