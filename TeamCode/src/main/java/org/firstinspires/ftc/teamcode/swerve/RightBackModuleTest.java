package org.firstinspires.ftc.teamcode.swerve;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.swerve.SwerveConstants;
import org.firstinspires.ftc.teamcode.swerve.SwerveModule;

@TeleOp(name = "Right Back Module Test", group = "Swerve")
public class RightBackModuleTest extends OpMode {

    private SwerveModule rightBack;

    @Override
    public void init() {

        rightBack = new SwerveModule(
                hardwareMap,
                SwerveConstants.RIGHT_BACK_DRIVE_MOTOR,
                SwerveConstants.RIGHT_BACK_STEER_SERVO,
                SwerveConstants.RIGHT_BACK_ENCODER,
                SwerveConstants.RIGHT_BACK_DRIVE_REVERSED,
                SwerveConstants.RIGHT_BACK_STEER_REVERSED,
                SwerveConstants.RIGHT_BACK_OFFSET_DEGREES
        );

        telemetry.addLine("Right Back Module Test");
        telemetry.addLine("Ready");
        telemetry.update();
    }

    @Override
    public void loop() {

        // Left stick controls the drive motor.
        double drivePower = -gamepad1.left_stick_y;
        rightBack.setDrivePower(drivePower);

        // Triggers control the steering.
        double steeringPower =
                gamepad1.right_trigger - gamepad1.left_trigger;

        rightBack.setSteeringPower(steeringPower);

        telemetry.addData(
                "Encoder Voltage",
                "%.3f V",
                rightBack.getEncoderVoltage()
        );

        telemetry.addData(
                "Raw Angle",
                "%.1f°",
                rightBack.getRawAngleDegrees()
        );

        telemetry.addData(
                "Angle",
                "%.1f°",
                rightBack.getAngleDegrees()
        );

        telemetry.addData(
                "Drive Power",
                "%.2f",
                drivePower
        );

        telemetry.addData(
                "Steering Power",
                "%.2f",
                steeringPower
        );

        telemetry.update();
    }

    @Override
    public void stop() {
        if (rightBack != null) {
            rightBack.stop();
        }
    }
}