package org.firstinspires.ftc.teamcode.swerve;

public final class SwerveConstants {

    private SwerveConstants() {
        // Prevent creating an instance of this class.
    }

    // ============================================================
    // ROBOT DIMENSIONS
    // ============================================================

    /*
     * These came directly from your Pedro Constants.java.
     *
     * IMPORTANT:
     * Pedro's Pose used these values as:
     *
     *     X = HALF_LENGTH
     *     Y = HALF_WIDTH
     *
     * Verify the units before using these for kinematics.
     *
     * If these are millimeters from your CAD, we will convert them
     * to inches later.
     */
    public static final double HALF_LENGTH = 131.5;
    public static final double HALF_WIDTH = 119.7;


    // ============================================================
    // LEFT FRONT POD
    // ============================================================

    public static final String LEFT_FRONT_DRIVE_MOTOR =
            "leftFrontMotor";

    public static final String LEFT_FRONT_STEER_SERVO =
            "leftFrontServo";

    public static final String LEFT_FRONT_ENCODER =
            "leftFrontEncoder";

    public static final boolean LEFT_FRONT_DRIVE_REVERSED =
            false;

    public static final boolean LEFT_FRONT_STEER_REVERSED =
            false;

    public static final double LEFT_FRONT_OFFSET_DEGREES =
            0.0;


    // ============================================================
    // RIGHT FRONT POD
    // ============================================================

    public static final String RIGHT_FRONT_DRIVE_MOTOR =
            "rightFrontMotor";

    public static final String RIGHT_FRONT_STEER_SERVO =
            "rightFrontServo";

    public static final String RIGHT_FRONT_ENCODER =
            "rightFrontEncoder";

    public static final boolean RIGHT_FRONT_DRIVE_REVERSED =
            false;

    /*
     * Your Pedro configuration had:
     *
     * DcMotorSimple.Direction.REVERSE
     *
     * for the servo.
     */
    public static final boolean RIGHT_FRONT_STEER_REVERSED =
            true;

    public static final double RIGHT_FRONT_OFFSET_DEGREES =
            0.0;


    // ============================================================
    // LEFT BACK POD
    // ============================================================

    public static final String LEFT_BACK_DRIVE_MOTOR =
            "leftBackMotor";

    public static final String LEFT_BACK_STEER_SERVO =
            "leftBackServo";

    public static final String LEFT_BACK_ENCODER =
            "leftBackEncoder";

    /*
     * Your Pedro configuration had the drive motor reversed.
     */
    public static final boolean LEFT_BACK_DRIVE_REVERSED =
            true;

    public static final boolean LEFT_BACK_STEER_REVERSED =
            true;

    /*
     * This came from:
     *
     * Math.toRadians(55)
     */
    public static final double LEFT_BACK_OFFSET_DEGREES =
            55.0;


    // ============================================================
    // RIGHT BACK POD
    // ============================================================

    public static final String RIGHT_BACK_DRIVE_MOTOR =
            "rightBackMotor";

    public static final String RIGHT_BACK_STEER_SERVO =
            "rightBackServo";

    public static final String RIGHT_BACK_ENCODER =
            "rightBackEncoder";

    public static final boolean RIGHT_BACK_DRIVE_REVERSED =
            false;

    public static final boolean RIGHT_BACK_STEER_REVERSED =
            false;

    /*
     * This came from:
     *
     * Math.toRadians(353.1)
     */
    public static final double RIGHT_BACK_OFFSET_DEGREES =
            353.1;


    // ============================================================
    // ANALOG ENCODER
    // ============================================================

    /*
     * Your Pedro CoaxialPod configuration used:
     *
     * minimum = 0.0
     * maximum = 3.3
     *
     * These are NOT necessarily the actual measured minimum
     * and maximum of your encoders.
     *
     * Replace these with the values from your analog min/max
     * calibration once we finish that test.
     */
    public static final double ENCODER_MIN_VOLTAGE = 0.0;
    public static final double ENCODER_MAX_VOLTAGE = 3.3;


    // ============================================================
    // STEERING PID
    // ============================================================

    /*
     * These are the starting values you had in Pedro:
     *
     * P = 0.001
     * I = 0
     * D = 0.0005
     * F = 0
     *
     * We are NOT assuming these are good values yet.
     */
    public static final double STEER_KP = 0.001;
    public static final double STEER_KI = 0.0;
    public static final double STEER_KD = 0.0005;


    // ============================================================
    // OUTPUT LIMITS
    // ============================================================

    /*
     * Keep steering power low while testing.
     *
     * We can increase this after the pod responds correctly.
     */
    public static final double STEER_MAX_POWER = 1.0;

    /*
     * Drive motor maximum.
     */
    public static final double DRIVE_MAX_POWER = 1.0;


    // ============================================================
    // SWERVE MODULE LOCATIONS
    // ============================================================

    /*
     * Robot coordinate system:
     *
     *        FRONT
     *
     *     +X
     *      ↑
     *
     *  LF       RF
     *
     *
     *  LB       RB
     *
     *        BACK
     *
     * Pedro was using +X forward and +Y left.
     */

    public static final double LEFT_FRONT_X =
            HALF_LENGTH;

    public static final double LEFT_FRONT_Y =
            HALF_WIDTH;

    public static final double RIGHT_FRONT_X =
            HALF_LENGTH;

    public static final double RIGHT_FRONT_Y =
            -HALF_WIDTH;

    public static final double LEFT_BACK_X =
            -HALF_LENGTH;

    public static final double LEFT_BACK_Y =
            HALF_WIDTH;

    public static final double RIGHT_BACK_X =
            -HALF_LENGTH;

    public static final double RIGHT_BACK_Y =
            -HALF_WIDTH;
}