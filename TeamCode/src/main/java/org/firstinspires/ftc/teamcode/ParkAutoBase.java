package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

/**
 * ParkAutoBase
 * ------------
 * The shared "park" plan that all four Autos use. The Red and Blue Autos
 * are the same path, just mirrored: RED turns RIGHT, BLUE turns LEFT.
 *
 * BIOBUZZ (2026-27) points this Auto goes for:
 *   - LEAVE: 3 points for driving off the starting wall in Auto
 *   - PARK:  5 points for being parked in your LOADING ZONE when Auto ends
 *
 * THE PLAN (every step is timed, so no encoders are needed on the wheels):
 *   1. Wait START_DELAY seconds (so you can stay out of a partner's way)
 *   2. Turn 90 degrees in place: RED turns RIGHT, BLUE turns LEFT
 *   3. Drive STRAIGHT into the loading zone    (earns LEAVE + PARK)
 *   4. Stop and stay still until Auto ends
 *
 *   (If the robot hits the wall while turning, set FORWARD_FIRST_TIME to
 *    about 0.3 so it scoots off the wall a little before it turns.)
 *
 * HOW TO TUNE (do this on a practice field!):
 *   - Turn is more or less than 90 degrees     -> change TURN_TIME
 *   - Robot stops short of / passes the zone   -> change the drive time in
 *                                                 the Close or Far Auto file
 * All of the times below are GUESSES until you test them.
 */
public abstract class ParkAutoBase extends LinearOpMode {

    // ---------------- TUNE THESE ----------------
    /** Seconds to wait before moving. Raise it if your partner needs to go first. */
    static final double START_DELAY = 0.0;

    /** Drive speed (0.0 to 1.0). Slower is more accurate. */
    static final double DRIVE_POWER = 0.5;

    /** Turning speed (0.0 to 1.0). */
    static final double TURN_POWER = 0.4;

    /** Seconds to drive forward BEFORE turning. 0 = turn right away. */
    static final double FORWARD_FIRST_TIME = 0.0;

    /** GUESS: seconds of turning to make about a 90 degree turn. */
    static final double TURN_TIME = 0.7;
    // --------------------------------------------

    protected RobotHardware robot = new RobotHardware();

    /**
     * Runs the whole park plan.
     * @param name          "RIGHT" or "LEFT" (just for the screen)
     * @param turnRight     true = turn right, false = turn left
     * @param parkDriveTime seconds to drive after the turn to reach the loading zone
     */
    protected void runParkAuto(String name, boolean turnRight, double parkDriveTime) {
        robot.init(hardwareMap);
        robot.gateClose();   // hold the preloaded POLLEN off the shooter wheel

        telemetry.addData("Auto", name);
        telemetry.addData("Turn", turnRight ? "RIGHT" : "LEFT");
        telemetry.addLine("Ready! Press PLAY.");
        telemetry.update();
        waitForStart();
        if (isStopRequested()) return;

        // No gate servo? Then turn the shooter wheel slowly backward while we
        // move, so the preloaded POLLEN can't roll into it and jam it.
        robot.shooterHoldBack();

        // Step 1: optional wait
        say("Waiting " + START_DELAY + " sec");
        sleep((long) (START_DELAY * 1000));

        // (Optional) scoot off the wall before turning
        if (FORWARD_FIRST_TIME > 0) {
            say("Scooting off the wall");
            driveForward(DRIVE_POWER, FORWARD_FIRST_TIME);
        }

        // Step 2: turn 90 degrees toward the loading zone
        if (turnRight) {
            say("Turning right");
            turnRight(TURN_POWER, TURN_TIME);
        } else {
            say("Turning left");
            turnLeft(TURN_POWER, TURN_TIME);
        }

        // Step 3: drive straight into the loading zone (LEAVE 3 + PARK 5 points)
        say("Driving straight to park");
        driveForward(DRIVE_POWER, parkDriveTime);

        // Step 4: stop and stay put
        robot.stopAll();
        say("Parked!");
        while (opModeIsActive()) {
            idle();
        }
    }

    // ---------------- SIMPLE MOVES ----------------

    /** Drive straight forward for a number of seconds, then stop. */
    protected void driveForward(double power, double seconds) {
        robot.drive(power, power);
        sleep((long) (seconds * 1000));
        robot.stopDrive();
        sleep(200); // short pause so the robot settles
    }

    /** Spin right in place for a number of seconds, then stop. */
    protected void turnRight(double power, double seconds) {
        robot.drive(power, -power);
        sleep((long) (seconds * 1000));
        robot.stopDrive();
        sleep(200);
    }

    /** Spin left in place for a number of seconds, then stop. */
    protected void turnLeft(double power, double seconds) {
        robot.drive(-power, power);
        sleep((long) (seconds * 1000));
        robot.stopDrive();
        sleep(200);
    }

    /** Show what step the robot is on. */
    protected void say(String step) {
        telemetry.addData("Step", step);
        telemetry.update();
    }
}
