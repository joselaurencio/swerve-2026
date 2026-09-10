package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "Swerve Voltage Position Test", group = "Test")
public class SwerveTest extends LinearOpMode {

    // ============================================================
    //                 TARGET ANALOG VOLTAGES
    // ============================================================

    private static final double LF_TARGET = 2.40;
    private static final double RF_TARGET = 1.66;
    private static final double LB_TARGET = 2.16;

    // Right Back is disabled for now.
    private static final boolean RB_ENABLED = false;
    private static final double RB_TARGET = 1.50;


    // ============================================================
    //                 STEERING CONTROL
    // ============================================================

    // Lower than before to reduce oscillation.
    private static final double STEERING_KP = 0.65;

    // Maximum power when far away from target.
    private static final double MAX_STEER_POWER = 0.35;

    // When closer than this, completely stop.
    private static final double VOLTAGE_TOLERANCE = 0.035;

    // When inside this zone, use very low power.
    private static final double SLOW_ZONE = 0.15;

    // Maximum power when inside slow zone.
    private static final double SLOW_ZONE_POWER = 0.10;

    // Encoder range.
    private static final double ENCODER_RANGE = 3.2;


    // ============================================================
    //                 HARDWARE NAMES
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
            "LEFT FRONT",
            "RIGHT FRONT",
            "LEFT BACK",
            "RIGHT BACK"
    };


    // ============================================================
    //                 STEERING DIRECTIONS
    // ============================================================

    private static final double[] STEER_DIRECTION = {
            1.0,    // LF
            -1.0,   // RF
            -1.0,   // LB
            1.0     // RB
    };


    // ============================================================
    //                 HARDWARE
    // ============================================================

    private final DcMotorEx[] motors = new DcMotorEx[4];
    private final CRServo[] servos = new CRServo[4];
    private final AnalogInput[] encoders = new AnalogInput[4];


    // ============================================================
    //                 VARIABLES
    // ============================================================

    private final double[] targets = new double[4];

    private final double[] currentVoltage = new double[4];

    private final double[] error = new double[4];

    private final double[] servoPower = new double[4];


    @Override
    public void runOpMode() {

        initializeHardware();

        targets[0] = LF_TARGET;
        targets[1] = RF_TARGET;
        targets[2] = LB_TARGET;

        if (RB_ENABLED) {
            targets[3] = RB_TARGET;
        }


        telemetry.addLine("================================");
        telemetry.addLine("   SWERVE VOLTAGE POSITION TEST");
        telemetry.addLine("================================");
        telemetry.addLine();
        telemetry.addLine("TARGETS:");
        telemetry.addData("Left Front", "%.2f V", LF_TARGET);
        telemetry.addData("Right Front", "%.2f V", RF_TARGET);
        telemetry.addData("Left Back", "%.2f V", LB_TARGET);

        if (RB_ENABLED) {
            telemetry.addData("Right Back", "%.2f V", RB_TARGET);
        } else {
            telemetry.addLine("Right Back = HOLD CURRENT");
        }

        telemetry.addLine();
        telemetry.addLine("Drive motors OFF.");
        telemetry.addLine("Press START.");
        telemetry.update();

        waitForStart();


        while (opModeIsActive()) {

            readEncoders();

            updateSteering();

            updateTelemetry();

        }

        stopRobot();
    }


    // ============================================================
    //                 INITIALIZE HARDWARE
    // ============================================================

    private void initializeHardware() {

        for (int i = 0; i < 4; i++) {

            motors[i] = hardwareMap.get(
                    DcMotorEx.class,
                    MOTOR_NAMES[i]
            );

            servos[i] = hardwareMap.get(
                    CRServo.class,
                    SERVO_NAMES[i]
            );

            encoders[i] = hardwareMap.get(
                    AnalogInput.class,
                    ENCODER_NAMES[i]
            );


            motors[i].setZeroPowerBehavior(
                    DcMotor.ZeroPowerBehavior.BRAKE
            );

            motors[i].setMode(
                    DcMotor.RunMode.RUN_WITHOUT_ENCODER
            );

            motors[i].setPower(0);

            servos[i].setPower(0);
        }
    }


    // ============================================================
    //                 READ ENCODERS
    // ============================================================

    private void readEncoders() {

        for (int i = 0; i < 4; i++) {

            currentVoltage[i] =
                    encoders[i].getVoltage();
        }


        // Hold RB at its current position.
        if (!RB_ENABLED) {

            targets[3] =
                    currentVoltage[3];
        }
    }


    // ============================================================
    //                 STEERING CONTROL
    // ============================================================

    private void updateSteering() {

        for (int i = 0; i < 4; i++) {

            error[i] =
                    shortestVoltageError(
                            targets[i],
                            currentVoltage[i]
                    );


            double absoluteError =
                    Math.abs(error[i]);


            // ====================================================
            // AT TARGET
            // ====================================================

            if (absoluteError <
                    VOLTAGE_TOLERANCE) {

                servoPower[i] = 0;

                servos[i].setPower(0);

                continue;
            }


            // ====================================================
            // P CONTROL
            // ====================================================

            double power =
                    error[i] * STEERING_KP;


            // ====================================================
            // SLOW DOWN NEAR TARGET
            // ====================================================

            if (absoluteError < SLOW_ZONE) {

                power =
                        clamp(
                                power,
                                -SLOW_ZONE_POWER,
                                SLOW_ZONE_POWER
                        );
            }


            // Apply physical servo direction.
            power *= STEER_DIRECTION[i];


            // ====================================================
            // MAX POWER LIMIT
            // ====================================================

            power =
                    clamp(
                            power,
                            -MAX_STEER_POWER,
                            MAX_STEER_POWER
                    );


            servoPower[i] = power;

            servos[i].setPower(power);
        }
    }


    // ============================================================
    //             SHORTEST VOLTAGE ERROR
    // ============================================================

    private double shortestVoltageError(
            double target,
            double current) {

        double difference =
                target - current;


        while (difference >
                ENCODER_RANGE / 2.0) {

            difference -= ENCODER_RANGE;
        }


        while (difference <
                -ENCODER_RANGE / 2.0) {

            difference += ENCODER_RANGE;
        }


        return difference;
    }


    // ============================================================
    //                    CLAMP
    // ============================================================

    private double clamp(
            double value,
            double min,
            double max) {

        return Math.max(
                min,
                Math.min(
                        max,
                        value
                )
        );
    }


    // ============================================================
    //                    TELEMETRY
    // ============================================================

    private void updateTelemetry() {

        telemetry.clearAll();

        telemetry.addLine(
                "===== SWERVE POSITION TEST ====="
        );

        telemetry.addLine();

        for (int i = 0; i < 4; i++) {

            telemetry.addLine(
                    "----- " + LABELS[i] + " -----"
            );

            telemetry.addData(
                    "Target",
                    "%.3f V",
                    targets[i]
            );

            telemetry.addData(
                    "Current",
                    "%.3f V",
                    currentVoltage[i]
            );

            telemetry.addData(
                    "Error",
                    "%+.3f V",
                    error[i]
            );

            telemetry.addData(
                    "Servo Power",
                    "%+.3f",
                    servoPower[i]
            );

            telemetry.addData(
                    "Status",
                    Math.abs(error[i]) <
                            VOLTAGE_TOLERANCE
                            ? "AT TARGET"
                            : "MOVING"
            );
        }

        telemetry.addLine();

        telemetry.addLine(
                "TARGETS:"
        );

        telemetry.addData(
                "LF",
                "%.2f V",
                LF_TARGET
        );

        telemetry.addData(
                "RF",
                "%.2f V",
                RF_TARGET
        );

        telemetry.addData(
                "LB",
                "%.2f V",
                LB_TARGET
        );

        if (RB_ENABLED) {

            telemetry.addData(
                    "RB",
                    "%.2f V",
                    RB_TARGET
            );

        } else {

            telemetry.addData(
                    "RB",
                    "HOLD"
            );
        }

        telemetry.update();
    }


    // ============================================================
    //                    STOP ROBOT
    // ============================================================

    private void stopRobot() {

        for (int i = 0; i < 4; i++) {

            if (motors[i] != null) {
                motors[i].setPower(0);
            }

            if (servos[i] != null) {
                servos[i].setPower(0);
            }
        }
    }
}