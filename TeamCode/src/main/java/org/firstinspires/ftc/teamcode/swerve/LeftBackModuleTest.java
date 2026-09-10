package org.firstinspires.ftc.teamcode.swerve;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "😈😈lb", group = "Swerve")
public class LeftBackModuleTest extends OpMode {

    private SwerveModule leftBack;

    @Override
    public void init() {

        leftBack = new SwerveModule(
                hardwareMap,
                SwerveConstants.LEFT_BACK_DRIVE_MOTOR,
                SwerveConstants.LEFT_BACK_STEER_SERVO,
                SwerveConstants.LEFT_BACK_ENCODER,
                SwerveConstants.LEFT_BACK_DRIVE_REVERSED,
                SwerveConstants.LEFT_BACK_STEER_REVERSED,
                SwerveConstants.LEFT_BACK_OFFSET_DEGREES
        );

        telemetry.addLine("Left Back Module Test");
        telemetry.addLine("Ready");
        telemetry.update();
    }

    @Override
    public void loop() {

        // Left stick controls the drive motor.
        double drivePower = -gamepad1.left_stick_y;
        leftBack.setDrivePower(drivePower);

        // Triggers control the steering servo.
        double steeringPower =
                gamepad1.right_trigger - gamepad1.left_trigger;

        leftBack.setSteeringPower(steeringPower);

        telemetry.addData(
                "Encoder Voltage",
                "%.3f V",
                leftBack.getEncoderVoltage()
        );

        telemetry.addData(
                "Raw Angle",
                "%.1f°",
                leftBack.getRawAngleDegrees()
        );

        telemetry.addData(
                "Angle",
                "%.1f°",
                leftBack.getAngleDegrees()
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
        if (leftBack != null) {
            leftBack.stop();
        }
    }
}
