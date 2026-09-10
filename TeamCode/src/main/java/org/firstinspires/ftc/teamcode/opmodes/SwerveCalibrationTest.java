package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "Swerve Calibration Test", group = "Diagnostics")
public class SwerveCalibrationTest extends OpMode {

    // ============================================================
    // HARDWARE NAMES
    // ============================================================

    private static final String[] MOTOR_NAMES = {
            "leftFrontMotor",
            "rightFrontMotor",
            "leftBackMotor",
            "rightBackMotor"
    };

    private static final String[] SERVO_NAMES = {
            "leftFrontServo",
            "rightFrontServo",
            "leftBackServo",
            "rightBackServo"
    };

    private static final String[] ENCODER_NAMES = {
            "leftFrontEncoder",
            "rightFrontEncoder",
            "leftBackEncoder",
            "rightBackEncoder"
    };

    private static final String[] LABELS = {
            "LF",
            "RF",
            "LB",
            "RB"
    };


    // ============================================================
    // POD HARDWARE
    // ============================================================

    private final DcMotorEx[] motors = new DcMotorEx[4];
    private final CRServo[] servos = new CRServo[4];
    private final AnalogInput[] encoders = new AnalogInput[4];


    // ============================================================
    // CALIBRATED POD POSITIONS
    //
    // These are ENCODER VOLTAGES.
    //
    // After calibration, replace these values with the numbers
    // you discover.
    // ============================================================

    private final double[] forwardVoltage = {
            0.0, 0.0, 0.0, 0.0
    };

    private final double[] backwardVoltage = {
            0.0, 0.0, 0.0, 0.0
    };

    private final double[] leftVoltage = {
            0.0, 0.0, 0.0, 0.0
    };

    private final double[] rightVoltage = {
            0.0, 0.0, 0.0, 0.0
    };


    // ============================================================
    // SETTINGS
    // ============================================================

    // Maximum steering servo power during manual calibration
    private double manualServoPower = 0.25;

    // Maximum steering power when automatically moving to target
    private double automaticServoPower = 0.20;

    // How close the encoder voltage must be to target
    private double positionTolerance = 0.03;

    // Simple proportional steering constant
    private double steeringKp = 0.8;

    // Drive motor power
    private double drivePower = 0.30;


    // ============================================================
    // STATE
    // ============================================================

    private int activePod = 0;

    private boolean automaticSteering = false;

    private TargetDirection targetDirection = TargetDirection.NONE;

    private enum TargetDirection {
        NONE,
        FORWARD,
        BACKWARD,
        LEFT,
        RIGHT
    }


    // Button edge detection
    private boolean lastA = false;
    private boolean lastB = false;
    private boolean lastX = false;
    private boolean lastY = false;

    private boolean lastUp = false;
    private boolean lastDown = false;
    private boolean lastLeft = false;
    private boolean lastRight = false;


    @Override
    public void init() {

        for (int i = 0; i < 4; i++) {

            motors[i] = hardwareMap.get(
                    DcMotorEx.class,
                    MOTOR_NAMES[i]
            );

            motors[i].setZeroPowerBehavior(
                    DcMotor.ZeroPowerBehavior.BRAKE
            );

            servos[i] = hardwareMap.get(
                    CRServo.class,
                    SERVO_NAMES[i]
            );

            servos[i].setPower(0);

            encoders[i] = hardwareMap.get(
                    AnalogInput.class,
                    ENCODER_NAMES[i]
            );
        }

        telemetry.addLine("SWERVE CALIBRATION TEST");
        telemetry.addLine();
        telemetry.addLine("A/B/X/Y = select pod");
        telemetry.addLine("Right Stick X = manually steer selected pod");
        telemetry.addLine();
        telemetry.addLine("D-Pad UP    = save FORWARD");
        telemetry.addLine("D-Pad DOWN  = save BACKWARD");
        telemetry.addLine("D-Pad LEFT  = save LEFT");
        telemetry.addLine("D-Pad RIGHT = save RIGHT");
        telemetry.addLine();
        telemetry.addLine("START + A/B/X/Y = automatic direction test");
        telemetry.update();
    }


    @Override
    public void loop() {

        // ========================================================
        // SELECT ACTIVE POD
        // ========================================================

        if (gamepad1.a && !lastA) {
            activePod = 0;
        }

        if (gamepad1.b && !lastB) {
            activePod = 1;
        }

        if (gamepad1.x && !lastX) {
            activePod = 2;
        }

        if (gamepad1.y && !lastY) {
            activePod = 3;
        }


        // ========================================================
        // CALIBRATION / SAVE POSITIONS
        // ========================================================

        if (gamepad1.dpad_up && !lastUp) {

            forwardVoltage[activePod] =
                    encoders[activePod].getVoltage();

            automaticSteering = false;

        }

        if (gamepad1.dpad_down && !lastDown) {

            backwardVoltage[activePod] =
                    encoders[activePod].getVoltage();

            automaticSteering = false;

        }

        if (gamepad1.dpad_left && !lastLeft) {

            leftVoltage[activePod] =
                    encoders[activePod].getVoltage();

            automaticSteering = false;

        }

        if (gamepad1.dpad_right && !lastRight) {

            rightVoltage[activePod] =
                    encoders[activePod].getVoltage();

            automaticSteering = false;

        }


        // ========================================================
        // AUTOMATIC TEST MODE
        //
        // START + A = forward
        // START + B = backward
        // START + X = left
        // START + Y = right
        // ========================================================

        if (gamepad1.start && gamepad1.a) {

            targetDirection = TargetDirection.FORWARD;
            automaticSteering = true;

        } else if (gamepad1.start && gamepad1.b) {

            targetDirection = TargetDirection.BACKWARD;
            automaticSteering = true;

        } else if (gamepad1.start && gamepad1.x) {

            targetDirection = TargetDirection.LEFT;
            automaticSteering = true;

        } else if (gamepad1.start && gamepad1.y) {

            targetDirection = TargetDirection.RIGHT;
            automaticSteering = true;
        }


        // ========================================================
        // STEERING
        // ========================================================

        if (automaticSteering) {

            for (int i = 0; i < 4; i++) {

                double target = getTargetVoltage(
                        i,
                        targetDirection
                );

                if (target > 0) {

                    double current =
                            encoders[i].getVoltage();

                    double error =
                            getWrappedVoltageError(
                                    target,
                                    current
                            );

                    double power =
                            error * steeringKp;

                    power = clamp(
                            power,
                            -automaticServoPower,
                            automaticServoPower
                    );

                    if (Math.abs(error) < positionTolerance) {
                        power = 0;
                    }

                    servos[i].setPower(power);
                }
            }

        } else {

            // Manual steering of selected pod

            double steerInput =
                    gamepad1.right_stick_x;

            if (Math.abs(steerInput) < 0.05) {
                steerInput = 0;
            }

            for (int i = 0; i < 4; i++) {

                if (i == activePod) {

                    servos[i].setPower(
                            steerInput * manualServoPower
                    );

                } else {

                    servos[i].setPower(0);
                }
            }
        }


        // ========================================================
        // DRIVE MOTORS
        //
        // Left stick Y = all motors forward/backward
        // Left stick X = currently ignored
        //
        // This is intentionally simple for testing.
        // ========================================================

        double drive =
                -gamepad1.left_stick_y * drivePower;

        for (int i = 0; i < 4; i++) {
            motors[i].setPower(drive);
        }


        // ========================================================
        // TELEMETRY
        // ========================================================

        telemetry.addLine("===== SWERVE CALIBRATION =====");

        telemetry.addData(
                "ACTIVE POD",
                LABELS[activePod]
        );

        telemetry.addData(
                "MODE",
                automaticSteering
                        ? "AUTOMATIC"
                        : "MANUAL"
        );

        telemetry.addData(
                "TARGET",
                targetDirection
        );

        telemetry.addLine();

        for (int i = 0; i < 4; i++) {

            double voltage =
                    encoders[i].getVoltage();

            telemetry.addLine(
                    LABELS[i] +
                            (i == activePod ? " <ACTIVE>" : "")
            );

            telemetry.addData(
                    "  Voltage",
                    "%.3f V",
                    voltage
            );

            telemetry.addData(
                    "  Forward",
                    "%.3f",
                    forwardVoltage[i]
            );

            telemetry.addData(
                    "  Backward",
                    "%.3f",
                    backwardVoltage[i]
            );

            telemetry.addData(
                    "  Left",
                    "%.3f",
                    leftVoltage[i]
            );

            telemetry.addData(
                    "  Right",
                    "%.3f",
                    rightVoltage[i]
            );

            telemetry.addLine();
        }

        telemetry.addData(
                "Drive Power",
                "%.2f",
                drive
        );

        telemetry.update();


        // ========================================================
        // SAVE BUTTON STATES
        // ========================================================

        lastA = gamepad1.a;
        lastB = gamepad1.b;
        lastX = gamepad1.x;
        lastY = gamepad1.y;

        lastUp = gamepad1.dpad_up;
        lastDown = gamepad1.dpad_down;
        lastLeft = gamepad1.dpad_left;
        lastRight = gamepad1.dpad_right;
    }


    // ============================================================
    // GET TARGET
    // ============================================================

    private double getTargetVoltage(
            int pod,
            TargetDirection direction
    ) {

        switch (direction) {

            case FORWARD:
                return forwardVoltage[pod];

            case BACKWARD:
                return backwardVoltage[pod];

            case LEFT:
                return leftVoltage[pod];

            case RIGHT:
                return rightVoltage[pod];

            default:
                return -1;
        }
    }


    // ============================================================
    // ENCODER WRAP
    //
    // Analog encoder is approximately 0-3.2 V for 0-360°.
    // This makes the error wrap around correctly.
    // ============================================================

    private double getWrappedVoltageError(
            double target,
            double current
    ) {

        double error = target - current;

        double fullRange = 3.2;

        while (error > fullRange / 2.0) {
            error -= fullRange;
        }

        while (error < -fullRange / 2.0) {
            error += fullRange;
        }

        return error;
    }


    private double clamp(
            double value,
            double min,
            double max
    ) {

        return Math.max(
                min,
                Math.min(max, value)
        );
    }


    @Override
    public void stop() {

        for (DcMotorEx motor : motors) {
            motor.setPower(0);
        }

        for (CRServo servo : servos) {
            servo.setPower(0);
        }
    }
}