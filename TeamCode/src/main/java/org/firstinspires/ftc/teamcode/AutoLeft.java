package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Auto Left
 * Path: turn LEFT 90 degrees in place, drive STRAIGHT into the loading zone, stop.
 * (Red alliance usually uses Right, Blue alliance usually uses Left.
 *  Just pick whichever way your loading zone is.)
 *
 * TUNE: change DRIVE_TIME if the robot stops short of or drives past the zone.
 * Turn amount and speeds are in ParkAutoBase.java.
 */
@Autonomous(name = "Auto Left", group = "Auto", preselectTeleOp = "Main TeleOp")
public class AutoLeft extends ParkAutoBase {

    /** GUESS: seconds to drive straight after the turn. */
    static final double DRIVE_TIME = 1.5;

    @Override
    public void runOpMode() {
        runParkAuto("LEFT", false, DRIVE_TIME);
    }
}
