package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.PwmControl;

@TeleOp(name = "LF PWM Disable Test", group = "Diagnostics")
public class SwerveTest extends OpMode {

    private CRServo leftFrontServo;
    private AnalogInput leftFrontEncoder;

    @Override
    public void init() {

        leftFrontServo = hardwareMap.get(
                CRServo.class,
                "leftFrontServo"
        );

        leftFrontEncoder = hardwareMap.get(
                AnalogInput.class,
                "leftFrontEncoder"
        );

        // Completely disable the servo's PWM signal.
        if (leftFrontServo instanceof PwmControl) {
            ((PwmControl) leftFrontServo).setPwmDisable();
        }

        telemetry.addLine("LF PWM DISABLE TEST");
        telemetry.addLine();
        telemetry.addLine("PWM IS DISABLED");
        telemetry.addLine("Try to manually rotate the pod.");
        telemetry.update();
    }

    @Override
    public void loop() {

        // Keep PWM disabled.
        if (leftFrontServo instanceof PwmControl) {
            ((PwmControl) leftFrontServo).setPwmDisable();
        }

        telemetry.addLine("LF PWM DISABLE TEST");
        telemetry.addData(
                "Encoder",
                "%.4f V",
                leftFrontEncoder.getVoltage()
        );
        telemetry.addLine();
        telemetry.addLine("PWM DISABLED");
        telemetry.addLine("Try rotating the LF pod.");

        telemetry.update();
    }

    @Override
    public void stop() {

        if (leftFrontServo instanceof PwmControl) {
            ((PwmControl) leftFrontServo).setPwmDisable();
        }
    }
}