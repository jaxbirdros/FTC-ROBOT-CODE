package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * GateSetup
 * ---------
 * Finds the closed and open positions of the gate servo and saves them on the
 * robot. No typing numbers and no rebuilding. Main TeleOp and the Autos read
 * the saved positions by themselves.
 *
 * Put the arm on the servo like this:
 *   1. Take the horn and arm OFF the servo.
 *   2. Press PLAY. The servo turns to the middle and stays there.
 *   3. Push the horn on so the arm points straight along the bent bar, toward
 *      the flywheel. Put the horn screw in.
 *
 * Then save the two positions:
 *   Hold D-pad UP / DOWN ->  swing the arm slowly
 *   X  ->  save this spot as CLOSED (arm over the ramp, blocks the ball)
 *   Y  ->  save this spot as OPEN   (arm outside the bar, ball rolls past)
 *   Hold A  ->  go to the saved CLOSED spot, to check it
 *   Hold B  ->  go to the saved OPEN spot, to check it
 *
 * If the servo buzzes, it is pushing on something. Move it back a little
 * before you save.
 */
@TeleOp(name = "Gate Setup", group = "Test")
public class GateSetup extends LinearOpMode {

    /** How fast the D-pad swings the arm (0.10 is about 18 degrees a second). */
    static final double SWING_SPEED = 0.10;

    @Override
    public void runOpMode() {
        RobotHardware robot = new RobotHardware();
        robot.init(hardwareMap);

        if (robot.gate == null) {
            telemetry.addLine("No \"gate\" servo in the config.");
            telemetry.addLine("Add it: Configure Robot, Servos, port 0, name it gate.");
            telemetry.update();
            waitForStart();
            return;
        }

        // Spots saved so far. NaN means not saved yet.
        double closed = robot.gateClosedPosition;
        double open   = robot.gateOpenPosition;
        double position = 0.50;   // start in the middle
        String message = "";

        telemetry.addLine("The servo will turn to the middle when you press PLAY.");
        telemetry.addLine("Putting the arm on for the first time? Take it off first.");
        telemetry.update();
        waitForStart();

        ElapsedTime loopTimer = new ElapsedTime();
        boolean xWasPressed = false;
        boolean yWasPressed = false;

        while (opModeIsActive()) {
            double seconds = loopTimer.seconds();
            loopTimer.reset();

            if (gamepad1.dpad_up)   position += SWING_SPEED * seconds;
            if (gamepad1.dpad_down) position -= SWING_SPEED * seconds;
            if (gamepad1.a && !Double.isNaN(closed)) position = closed;
            if (gamepad1.b && !Double.isNaN(open))   position = open;
            position = RobotHardware.clamp(position,
                    RobotHardware.GATE_LOWEST, RobotHardware.GATE_HIGHEST);
            robot.gate.setPosition(position);

            boolean savePressed = false;
            if (gamepad1.x && !xWasPressed) { closed = position; savePressed = true; }
            if (gamepad1.y && !yWasPressed) { open   = position; savePressed = true; }
            xWasPressed = gamepad1.x;
            yWasPressed = gamepad1.y;

            if (savePressed) {
                robot.saveGatePositions(closed, open);
                // Look at what was really saved, not what we hoped was saved.
                boolean worked = same(closed, robot.gateClosedPosition)
                              && same(open, robot.gateOpenPosition);
                message = worked ? "Saved!" : "SAVE FAILED, try again";
            }

            telemetry.addData("Arm is at", "%.3f", position);
            telemetry.addData("CLOSED (X saves, A checks)", show(closed));
            telemetry.addData("OPEN   (Y saves, B checks)", show(open));
            telemetry.addLine(message);
            if (robot.gateIsSetUp()) {
                telemetry.addLine("GATE IS SET. You can run Main TeleOp now.");
            } else if (!Double.isNaN(closed) && !Double.isNaN(open)) {
                telemetry.addLine("Closed and open are the same spot. Save one again.");
            } else {
                telemetry.addLine("Hold D-pad up/down to swing the arm.");
            }
            telemetry.update();
        }
    }

    private static boolean same(double a, double b) {
        return (Double.isNaN(a) && Double.isNaN(b)) || Math.abs(a - b) < 0.0001;
    }

    private static String show(double position) {
        return Double.isNaN(position) ? "not saved yet" : String.format("%.3f", position);
    }
}
