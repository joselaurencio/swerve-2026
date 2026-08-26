package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

/**
 * PURE HARDWARE VERIFICATION -- no Pedro, no kinematics, no closed loop.
 *
 * CONTROLS
 *   A / B / X / Y  hold to spin that pod's DRIVE motor.
 *                  Pressing one also makes it the ACTIVE pod for servo testing.
 *   Left bumper    hold WITH a face button to drive that motor in reverse
 *
 *   STEERING the active pod -- any of these three, whichever your pad supports:
 *     Right stick X   analog, best for fine alignment
 *     Triggers        analog (RT one way, LT the other)
 *     Right bumper    digital, full servoPower -- works on ANY gamepad
 *
 *   Dpad up/down   drive motor power
 *   Dpad left/rt   servo power cap
 *   Back           reset the recorded voltage ranges
 *
 * The RAW INPUT block in telemetry shows what the gamepad is actually sending.
 * If you are holding a trigger and RT stays 0.00, your triggers are not being
 * reported -- on a Logitech F310 check the D/X switch on the back is set to X.
 *
 * PUT THE ROBOT ON BLOCKS.
 *
 * WHAT TO LOOK FOR
 *   1. Correct wheel spins for each face button. If not, motor names are swapped.
 *   2. Drive ticks count up while spinning. If stuck at 0, encoder cable is off.
 *   3. Triggers rotate the ACTIVE pod, and THAT SAME POD's voltage changes.
 *      If the servo moves but a DIFFERENT pod's voltage changes, the servo,
 *      motor and encoder are not all wired to the same physical pod. Fix the
 *      harness now -- during Swerve Offsets Test this looks like a bad offset
 *      and you will chase it for an hour.
 *   4. Sweep each pod a few full turns. The recorded range should land near
 *      0.00 - 3.20 V and the wrap counter should climb. A range that barely
 *      moves means a dead analog channel, most likely the joiner board pairing.
 *
 * Missing or misnamed devices do NOT crash init -- they are named in telemetry.
 */
@TeleOp(name = "Pod Config Test", group = "Diagnostics")
public class PodConfigTest extends OpMode {

    // Must match the Driver Station config exactly, and match Constants.java.
    private static final String[] MOTOR_NAMES = {
            "leftFrontMotor", "rightFrontMotor", "leftBackMotor", "rightBackMotor"
    };
    private static final String[] SERVO_NAMES = {
            "leftFrontServo", "rightFrontServo", "leftBackServo", "rightBackServo"
    };
    private static final String[] ENCODER_NAMES = {
            "leftFrontEncoder", "rightFrontEncoder", "leftBackEncoder", "rightBackEncoder"
    };
    private static final String[] LABELS = {"LF (A)", "RF (B)", "LB (X)", "RB (Y)"};

    private final DcMotorEx[] motors = new DcMotorEx[4];
    private final CRServo[] servos = new CRServo[4];
    private final AnalogInput[] encoders = new AnalogInput[4];
    private final StringBuilder initErrors = new StringBuilder();

    // Recorded voltage range per encoder -- a poor man's Analog Min/Max Tuner.
    // Useful as a smoke test, but use Pedro's real tuner for the actual values.
    private final double[] vMin = {99, 99, 99, 99};
    private final double[] vMax = {-99, -99, -99, -99};
    private final double[] vLast = new double[4];
    private final int[] wraps = new int[4];
    private final boolean[] seeded = new boolean[4];

    private double drivePower = 0.30;
    private double servoPower = 0.30;
    private boolean driveReversed = false;
    private int active = 0;

    private boolean lastUp, lastDown, lastLeft, lastRight, lastLB, lastBack;

    @Override
    public void init() {
        for (int i = 0; i < 4; i++) {
            try {
                motors[i] = hardwareMap.get(DcMotorEx.class, MOTOR_NAMES[i]);
                motors[i].setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                motors[i].setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                motors[i].setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            } catch (Exception e) {
                initErrors.append("MISSING MOTOR: ").append(MOTOR_NAMES[i]).append("\n");
            }

            try {
                // Must be configured as "Continuous Rotation Servo" on the DS.
                // If it is configured as a plain Servo this get() throws.
                servos[i] = hardwareMap.get(CRServo.class, SERVO_NAMES[i]);
                servos[i].setPower(0);
            } catch (Exception e) {
                initErrors.append("MISSING/WRONG-TYPE SERVO: ").append(SERVO_NAMES[i])
                        .append("  (must be Continuous Rotation Servo)\n");
            }

            try {
                encoders[i] = hardwareMap.get(AnalogInput.class, ENCODER_NAMES[i]);
            } catch (Exception e) {
                initErrors.append("MISSING ANALOG: ").append(ENCODER_NAMES[i]).append("\n");
            }
        }

        if (initErrors.length() == 0) {
            telemetry.addLine("All 12 devices found. Ready.");
        } else {
            telemetry.addLine(">>> CONFIG PROBLEMS <<<");
            telemetry.addLine(initErrors.toString());
            telemetry.addLine("Fix these on the Driver Station, then re-init.");
        }
        telemetry.addLine();
        telemetry.addLine("ROBOT ON BLOCKS.");
        telemetry.addLine("A/B/X/Y = drive + select pod. Triggers = steer active pod.");
        telemetry.update();
    }

    @Override
    public void loop() {
        // ---------- adjustments ----------
        if (gamepad1.dpad_up && !lastUp) drivePower = Math.min(1.0, drivePower + 0.05);
        if (gamepad1.dpad_down && !lastDown) drivePower = Math.max(0.0, drivePower - 0.05);
        if (gamepad1.dpad_right && !lastRight) servoPower = Math.min(1.0, servoPower + 0.05);
        if (gamepad1.dpad_left && !lastLeft) servoPower = Math.max(0.0, servoPower - 0.05);
        if (gamepad1.back && !lastBack) resetRanges();

        lastUp = gamepad1.dpad_up;
        lastDown = gamepad1.dpad_down;
        lastLeft = gamepad1.dpad_left;
        lastRight = gamepad1.dpad_right;
        lastBack = gamepad1.back;

        // ---------- pod selection + drive ----------
        boolean[] pressed = {gamepad1.a, gamepad1.b, gamepad1.x, gamepad1.y};
        for (int i = 0; i < 4; i++) {
            if (pressed[i]) active = i;
        }

        // Hold left bumper along with a face button to run that motor backwards.
        driveReversed = gamepad1.left_bumper;
        double applied = driveReversed ? -drivePower : drivePower;
        for (int i = 0; i < 4; i++) {
            if (motors[i] != null) {
                motors[i].setPower(pressed[i] ? applied : 0.0);
            }
        }

        // ---------- steering: active pod only ----------
        // Three input sources so a gamepad that does not report triggers still
        // works. Whichever has the largest magnitude wins.
        double fromTrigger = gamepad1.right_trigger - gamepad1.left_trigger;
        double fromStick = gamepad1.right_stick_x;
        double fromBumper = gamepad1.right_bumper ? 1.0 : 0.0;

        double raw = fromTrigger;
        if (Math.abs(fromStick) > Math.abs(raw)) raw = fromStick;
        if (Math.abs(fromBumper) > Math.abs(raw)) raw = fromBumper;

        if (Math.abs(raw) < 0.05) raw = 0;   // stick deadband
        double steer = raw * servoPower;
        for (int i = 0; i < 4; i++) {
            if (servos[i] != null) {
                servos[i].setPower(i == active ? steer : 0.0);
            }
        }

        // ---------- sample encoders ----------
        for (int i = 0; i < 4; i++) {
            if (encoders[i] == null) continue;
            double v = encoders[i].getVoltage();

            if (v < vMin[i]) vMin[i] = v;
            if (v > vMax[i]) vMax[i] = v;

            // A jump of more than half the span in one loop is a wrap, not motion.
            if (seeded[i] && Math.abs(v - vLast[i]) > 1.6) wraps[i]++;
            vLast[i] = v;
            seeded[i] = true;
        }

        // ---------- telemetry ----------
        if (initErrors.length() > 0) {
            telemetry.addLine(">>> CONFIG PROBLEMS <<<");
            telemetry.addLine(initErrors.toString());
        }

        telemetry.addData("ACTIVE POD", LABELS[active]);
        telemetry.addData("Drive power", "%.2f %s", drivePower,
                driveReversed ? "(REVERSED)" : "(forward)");
        telemetry.addData("Servo power", "%.2f", servoPower);
        telemetry.addData("Steer cmd", "%+.2f", steer);
        telemetry.addLine("dpad u/d drive pwr | dpad l/r servo pwr | Back reset");
        telemetry.addLine();
        telemetry.addLine("RAW INPUT (should change when you press things)");
        telemetry.addData("  RT / LT", "%.2f / %.2f",
                gamepad1.right_trigger, gamepad1.left_trigger);
        telemetry.addData("  right stick X", "%.2f", gamepad1.right_stick_x);
        telemetry.addData("  bumpers R/L", "%s / %s",
                gamepad1.right_bumper, gamepad1.left_bumper);
        telemetry.addData("  faces ABXY", "%s %s %s %s",
                gamepad1.a, gamepad1.b, gamepad1.x, gamepad1.y);
        telemetry.addLine();

        for (int i = 0; i < 4; i++) {
            telemetry.addLine(LABELS[i] + (i == active ? "   <== ACTIVE" : ""));

            if (motors[i] == null) {
                telemetry.addData("  motor", "-- NOT FOUND --");
            } else {
                telemetry.addData("  motor", "pwr %.2f | ticks %6d | vel %7.1f",
                        motors[i].getPower(),
                        motors[i].getCurrentPosition(),
                        motors[i].getVelocity());
            }

            if (servos[i] == null) {
                telemetry.addData("  servo", "-- NOT FOUND --");
            } else {
                telemetry.addData("  servo", "pwr %+.2f", servos[i].getPower());
            }

            if (encoders[i] == null) {
                telemetry.addData("  encoder", "-- NOT FOUND --");
            } else {
                double v = vLast[i];
                // 3.2 not 3.3 -- MelonBotics' own conversion uses 3.2. The real
                // max comes from Pedro's Analog Min/Max Tuner later.
                double deg = (v / 3.2) * 360.0;
                telemetry.addData("  encoder", "%.3f V (~%5.1f deg)", v, deg);
                telemetry.addData("  range seen", "%.3f - %.3f V | wraps %d",
                        vMin[i] > 90 ? 0 : vMin[i],
                        vMax[i] < -90 ? 0 : vMax[i],
                        wraps[i]);
            }
        }

        telemetry.update();
    }

    private void resetRanges() {
        for (int i = 0; i < 4; i++) {
            vMin[i] = 99;
            vMax[i] = -99;
            wraps[i] = 0;
            seeded[i] = false;
        }
    }

    @Override
    public void stop() {
        for (DcMotorEx m : motors) if (m != null) m.setPower(0);
        for (CRServo s : servos) if (s != null) s.setPower(0);
    }
}