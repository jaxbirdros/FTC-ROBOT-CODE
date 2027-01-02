package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.ReadWriteFile;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;

import java.io.File;

/**
 * RobotHardware
 * -------------
 * All of the robot's motors live here, so the TeleOp and every Auto use the
 * exact same setup. If you change a motor direction or a speed, change it HERE
 * and it changes everywhere.
 *
 * MOTOR PORTS (set these names in the Driver Station: Configure Robot):
 *   Port 0  ->  "rightDrive"   right side of the drive train
 *   Port 1  ->  "leftDrive"    left side of the drive train
 *   Port 2  ->  "intake"       intake
 *   Port 3  ->  "shooter"      shooter (AndyMark 6000 RPM motor)
 *
 * SERVO PORT (optional):
 *   Servo port 0  ->  "gate"   arm that swings sideways over the ramp and
 *                              holds pollen off the shooter wheel
 *   If there is no "gate" in the config, the code still works without it.
 *
 * The code finds motors by NAME, not by port number, so the names in the
 * Driver Station config must match the names above exactly (capital letters too).
 */
public class RobotHardware {

    // ---------------------------------------------------------------
    //  MOTOR DIRECTIONS
    // ---------------------------------------------------------------

    /** GUESS: flip these if the robot drives backward when you push forward. */
    public static final DcMotorSimple.Direction LEFT_DRIVE_DIRECTION  = DcMotorSimple.Direction.REVERSE;
    public static final DcMotorSimple.Direction RIGHT_DRIVE_DIRECTION = DcMotorSimple.Direction.FORWARD;

    /** GUESS: flip this if the intake spits balls out instead of pulling them in. */
    public static final DcMotorSimple.Direction INTAKE_DIRECTION  = DcMotorSimple.Direction.FORWARD;

    /** Confirmed on the robot: FORWARD is the right way. */
    public static final DcMotorSimple.Direction SHOOTER_DIRECTION = DcMotorSimple.Direction.FORWARD;

    /** Intake power, 0.0 to 1.0. */
    public static final double INTAKE_POWER = 1.0;

    // ---------------------------------------------------------------
    //  SHOOTER POWER  (0.0 = stopped, 1.0 = full 6000 RPM)
    //  4 in AndyMark compliant flywheel, 70 degree hood. The chain goes
    //  from a big sprocket on the AndyMark 6000 RPM motor to a small one
    //  on the wheel axle (looks like 32 and 16 teeth), so the wheel spins
    //  about 2x faster than the motor.
    //
    //  The shooter's encoder reads 0 on this robot, so the shooter uses
    //  plain power. Dec 19 test: 0.50 power hits the HIVE perfectly
    //  from 4 ft (tested). The other steps are spaced 0.06 apart around it.
    // ---------------------------------------------------------------
    /*                                                  1 ft  2 ft  3 ft  4 ft  5 ft  6 ft */
    public static final double[] POWER_SETTINGS = {0.32, 0.38, 0.44, 0.50, 0.56, 0.62};
    public static final double   POWER_STEP     = 0.02;  // one Y/X press

    /** SAFETY CAP: Y can never push the shooter above this power. */
    public static final double SHOOTER_MAX_POWER = 0.75;

    // ---------------------------------------------------------------
    //  ANTI-STALL  (stops a POLLEN touching the wheel from jamming it)
    //  When you press A the shooter does this by itself:
    //    1. CLEAR: wheel and intake run backward for a moment, so the
    //              ball backs away from the wheel
    //    2. KICK:  wheel gets full power for a moment, to get moving
    //    3. RUN:   wheel goes to the normal distance power
    //  The intake can't feed a ball in until the wheel has had time to
    //  speed up. These numbers are GUESSES until you test them.
    // ---------------------------------------------------------------
    public static final double CLEAR_TIME  = 0.30;  // seconds backing the ball away
    public static final double CLEAR_POWER = 0.40;  // wheel power while backing away
    public static final double KICK_TIME   = 0.40;  // seconds at full power
    public static final double SPIN_UP_TIME = 2.50; // seconds to speed up before feeding

    /** While the shooter is off, the wheel turns slowly BACKWARD to push
     *  rolling balls away. Only used when there is NO gate servo.
     *  Set to 0 to turn this off. */
    public static final double HOLD_BACK_POWER = 0.15;

    // ---------------------------------------------------------------
    //  GATE SERVO  (Hitec HS-485HB, positions go from 0.0 to 1.0)
    //  The closed and open positions are NOT typed in here. Run the
    //  "Gate Setup" OpMode: it finds them and saves them on the robot.
    //  Until that is done, the gate is ignored and the servo never moves.
    // ---------------------------------------------------------------
    /** The servo is never sent past these, so it can't push on its end stops. */
    public static final double GATE_LOWEST  = 0.10;
    public static final double GATE_HIGHEST = 0.90;

    /** Seconds the arm gets to swing out of the way before the intake pushes
     *  a ball through. GUESS: raise it if the ball hits the arm. */
    public static final double GATE_MOVE_TIME = 0.35;

    /** The file on the robot that holds the two saved positions. */
    private static final String GATE_FILE = "gate_positions.txt";

    /** Leave at 1.0 with the sprockets that were on the robot Dec 28.
     *  After changing the WHEEL sprocket from 16 to 24 teeth, set this to 1.5.
     *  The motor then spins 1.5x faster so the wheel speed stays the same. */
    public static final double SPROCKET_FACTOR = 1.0;

    /** Encoder counts per motor turn (AndyMark NeveRest = 28). Only for the screen. */
    public static final double TICKS_PER_REV = 28;

    // ---------------------------------------------------------------
    //  THE MOTORS
    // ---------------------------------------------------------------
    public DcMotor   leftDrive;
    public DcMotor   rightDrive;
    public DcMotor   intake;
    public DcMotorEx shooter;
    public Servo     gate;      // null if the config has no "gate"

    /** The power the shooter runs at right now. Starts at the 4 ft setting. */
    public double shooterPower = POWER_SETTINGS[3];

    /** True after startShooter(), false after stopShooter(). */
    public boolean shooterIsOn = false;
    private final ElapsedTime shooterTimer = new ElapsedTime();
    private double clearTime = CLEAR_TIME;   // 0 when there is no ball to back away

    /** Saved gate positions. NaN means "not saved yet". */
    public double gateClosedPosition = Double.NaN;
    public double gateOpenPosition   = Double.NaN;
    private boolean gateIsOpen = false;
    private final ElapsedTime gateTimer = new ElapsedTime();

    /** Call this once at the start of every OpMode. */
    public void init(HardwareMap hardwareMap) {
        rightDrive = hardwareMap.get(DcMotor.class,   "rightDrive"); // port 0
        leftDrive  = hardwareMap.get(DcMotor.class,   "leftDrive");  // port 1
        intake     = hardwareMap.get(DcMotor.class,   "intake");     // port 2
        shooter    = hardwareMap.get(DcMotorEx.class, "shooter");    // port 3

        gate       = hardwareMap.tryGet(Servo.class,  "gate");       // servo port 0, optional
        loadGatePositions();

        leftDrive.setDirection(LEFT_DRIVE_DIRECTION);
        rightDrive.setDirection(RIGHT_DRIVE_DIRECTION);
        intake.setDirection(INTAKE_DIRECTION);
        shooter.setDirection(SHOOTER_DIRECTION);

        // Drive wheels stop hard when power is 0 (better for parking exactly).
        leftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        // The shooter coasts to a stop so the 6000 RPM motor isn't slammed.
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        leftDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rightDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        // Plain power, worked out by OUR code below. We don't use the motor's
        // built-in speed control, because if the encoder isn't reading (or
        // reads backward) that control slams the motor to full speed.
        shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        stopAll();
    }

    // ---------------------------------------------------------------
    //  EASY HELPER COMMANDS
    // ---------------------------------------------------------------

    /** Set left and right drive power (-1.0 to 1.0). */
    public void drive(double leftPower, double rightPower) {
        leftDrive.setPower(leftPower);
        rightDrive.setPower(rightPower);
    }

    public void stopDrive() { drive(0, 0); }

    public void intakeIn()   { intake.setPower(INTAKE_POWER); }
    public void intakeOut()  { intake.setPower(-INTAKE_POWER); }
    public void intakeStop() { intake.setPower(0); }

    /** Pick distance setting 0-5 (0 = 1 ft ... 5 = 6 ft). */
    public void setShooterStep(int step) {
        shooterPower = POWER_SETTINGS[step];
    }

    /** Nudge the power up (+1) or down (-1) by POWER_STEP. */
    public void bumpShooter(int direction) {
        shooterPower = clamp(shooterPower + direction * POWER_STEP, 0, SHOOTER_MAX_POWER);
    }

    /**
     * Start the shooter: CLEAR, then KICK, then RUN. Call again to unjam.
     * With a gate, the first start skips CLEAR because no ball is touching
     * the wheel. Calling it again while running does the full unjam.
     */
    public void startShooter() {
        clearTime = (hasGate() && !shooterIsOn) ? 0 : CLEAR_TIME;
        shooterIsOn = true;
        shooterTimer.reset();
    }

    public void stopShooter() { shooterIsOn = false; }

    /** Call this every loop. It sends the shooter the right power for right now. */
    public void updateShooter() {
        double t = shooterTimer.seconds();
        if (!shooterIsOn) {
            shooterHoldBack();
        } else if (t < clearTime) {
            shooter.setPower(-CLEAR_POWER);
        } else if (t < clearTime + KICK_TIME) {
            shooter.setPower(1.0);
        } else {
            double power = clamp(shooterPower, 0, SHOOTER_MAX_POWER);
            shooter.setPower(clamp(power * SPROCKET_FACTOR, 0, 1.0));
        }
    }

    /** True while the ball is being backed away from the wheel. */
    public boolean shooterIsClearing() {
        return shooterIsOn && shooterTimer.seconds() < clearTime;
    }

    /** True once the wheel has had time to speed up, so it's OK to feed. */
    public boolean shooterIsReady() {
        return shooterIsOn
                && shooterTimer.seconds() > clearTime + KICK_TIME + SPIN_UP_TIME;
    }

    /** Turn the wheel slowly backward so rolling balls stay off it. */
    public void shooterHoldBack() { shooter.setPower(hasGate() ? 0 : -HOLD_BACK_POWER); }

    // ---------------------------------------------------------------
    //  GATE COMMANDS
    // ---------------------------------------------------------------

    /** True if the servo is in the config AND Gate Setup has been done. */
    public boolean hasGate() { return gate != null && gateIsSetUp(); }

    /** True if both positions are saved and they aren't the same spot. */
    public boolean gateIsSetUp() {
        return Math.abs(gateOpenPosition - gateClosedPosition) > 0.05;  // false if either is NaN
    }

    public void gateClose() {
        if (!hasGate()) return;
        gateIsOpen = false;
        gate.setPosition(gateClosedPosition);
    }

    public void gateOpen() {
        if (!hasGate()) return;
        if (!gateIsOpen) gateTimer.reset();   // the arm starts swinging now
        gateIsOpen = true;
        gate.setPosition(gateOpenPosition);
    }

    /** True once the arm has had time to swing out of the way. */
    public boolean gateIsOutOfTheWay() {
        return gateIsOpen && gateTimer.seconds() > GATE_MOVE_TIME;
    }

    /** Save both positions on the robot, then read them back to check. */
    public void saveGatePositions(double closed, double open) {
        ReadWriteFile.writeFile(gateFile(), closed + "," + open);
        loadGatePositions();
    }

    /** Read the saved positions. Both become NaN if there is nothing saved. */
    public void loadGatePositions() {
        gateClosedPosition = Double.NaN;
        gateOpenPosition   = Double.NaN;
        if (!gateFile().exists()) return;
        try {
            String[] parts = ReadWriteFile.readFile(gateFile()).trim().split(",");
            double closed = Double.parseDouble(parts[0]);
            double open   = Double.parseDouble(parts[1]);
            gateClosedPosition = clamp(closed, GATE_LOWEST, GATE_HIGHEST);
            gateOpenPosition   = clamp(open,   GATE_LOWEST, GATE_HIGHEST);
        } catch (RuntimeException e) {
            // The file is damaged, so act like nothing is saved.
        }
    }

    private File gateFile() { return AppUtil.getInstance().getSettingsFile(GATE_FILE); }

    /** Fully stop the wheel (no power at all). */
    public void shooterOff() {
        shooterIsOn = false;
        shooter.setPower(0);
    }

    /** Measured shooter RPM. Shows 0 if the encoder wire isn't plugged in. */
    public double shooterMeasuredRpm() {
        return shooter.getVelocity() * 60.0 / TICKS_PER_REV;
    }

    public void stopAll() {
        stopDrive();
        intakeStop();
        shooterOff();
    }

    public static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
