package org.firstinspires.ftc.teamcode.swerve;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.swerve.SwerveConstants;

public class SwerveModule {

    private final DcMotor driveMotor;
    private final CRServo steeringServo;
    private final AnalogInput encoder;

    private final boolean driveReversed;
    private final boolean steeringReversed;
    private final double offsetDegrees;

    public SwerveModule(
            HardwareMap hardwareMap,
            String driveMotorName,
            String steeringServoName,
            String encoderName,
            boolean driveReversed,
            boolean steeringReversed,
            double offsetDegrees
    ) {
        driveMotor = hardwareMap.get(DcMotor.class, driveMotorName);
        steeringServo = hardwareMap.get(CRServo.class, steeringServoName);
        encoder = hardwareMap.get(AnalogInput.class, encoderName);

        this.driveReversed = driveReversed;
        this.steeringReversed = steeringReversed;
        this.offsetDegrees = offsetDegrees;

        driveMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Make sure the pod doesn't move when the robot initializes.
        // steeringServo.setPower(0.0);
    }

    public double getEncoderVoltage() {
        return encoder.getVoltage();
    }

    public double getRawAngleDegrees() {
        double voltage = getEncoderVoltage();

        double normalized =
                (voltage - SwerveConstants.ENCODER_MIN_VOLTAGE)
                        / (SwerveConstants.ENCODER_MAX_VOLTAGE
                        - SwerveConstants.ENCODER_MIN_VOLTAGE);

        normalized = Math.max(0.0, Math.min(1.0, normalized));

        return normalized * 360.0;
    }

    public double getAngleDegrees() {
        return normalizeAngle(getRawAngleDegrees() - offsetDegrees);
    }

    public void setSteeringPower(double power) {
        power = Math.max(
                -SwerveConstants.STEER_MAX_POWER,
                Math.min(SwerveConstants.STEER_MAX_POWER, power)
        );

        if (steeringReversed) {
            power = -power;
        }

        steeringServo.setPower(power);
    }

    public void stopSteering() {
        steeringServo.setPower(0.0);
    }

    public void setDrivePower(double power) {
        power = Math.max(
                -SwerveConstants.DRIVE_MAX_POWER,
                Math.min(SwerveConstants.DRIVE_MAX_POWER, power)
        );

        if (driveReversed) {
            power = -power;
        }

        driveMotor.setPower(power);
    }

    public void stopDrive() {
        driveMotor.setPower(0.0);
    }

    public void stop() {
        stopDrive();
        stopSteering();
    }

    private double normalizeAngle(double angle) {
        angle %= 360.0;

        if (angle < 0.0) {
            angle += 360.0;
        }

        return angle;
    }
}
