package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * MainTeleOp  (driver-controlled period)
 * ----------
 * CONTROLS (gamepad 1):
 *   Left stick up/down   ->  drive forward / backward (BOTH wheels the same way)
 *   Right stick left/right -> turn (one side forward, the other side backward)
 *   Right trigger        ->  intake IN  (hold). Once the screen says READY,
 *                            this also opens the gate so the ball shoots
 *   Left trigger         ->  intake OUT (hold, to spit out a stuck ball)
 *   A button             ->  shooter ON (press again to unjam it)
 *   B button             ->  shooter OFF
 *   Left bumper (hold)   ->  slow mode for lining up a shot
 *   D-pad UP             ->  shoot FARTHER: steps 1 -> 2 -> 3 -> 4 -> 5 -> 6 ft
 *   D-pad DOWN           ->  shoot CLOSER:  steps 6 -> 5 -> 4 -> 3 -> 2 -> 1 ft
 *                            (one step per press; starts at 4 ft)
 *   The Driver Hub screen shows the distance and RPM at the top.
 *   Y / X                ->  bump shooter power up / down 0.02
 *
 * When you press A, the wheel and intake back up for a moment to push the ball
 * off the wheel, then the wheel speeds up. The right trigger won't feed a ball
 * until the screen says READY (about 3 seconds). With the gate servo, the balls
 * wait at the gate instead, so the wheel doesn't need to back up first. Run
 * "Gate Setup" once before using the gate. Until then the gate is ignored.
 */
@TeleOp(name = "Main TeleOp", group = "Competition")
public class MainTeleOp extends LinearOpMode {

    /** How fast slow mode is (0.32 = 32% speed). */
    static final double SLOW_MODE_SPEED = 0.32;

    /** Top drive speed (1.0 = full). Lower it if the robot is too fast to control. */
    static final double MAX_DRIVE_SPEED = 1.0;

    @Override
    public void runOpMode() {
        RobotHardware robot = new RobotHardware();
        robot.init(hardwareMap);

        telemetry.addLine("Ready! Press PLAY.");
        telemetry.update();
        waitForStart();

        boolean aWasPressed = false;
        boolean yWasPressed = false;   // used so one press = one bump
        boolean xWasPressed = false;

        // Shooting distances the D-pad steps through (speeds are in RobotHardware).
        int[]    distanceFeet  = {1, 2, 3, 4, 5, 6};
        int step = 3;   // start at 4 ft (0 = 1 ft, 1 = 2 ft, 2 = 3 ft, ... 5 = 6 ft)
        robot.setShooterStep(step);
        boolean upWasPressed = false;
        boolean downWasPressed = false;

        while (opModeIsActive()) {

            // ----- DRIVE (arcade style) -----
            double forward = -gamepad1.left_stick_y;   // stick up is negative, so flip it
            double turn    =  gamepad1.right_stick_x;

            double leftPower  = forward + turn;
            double rightPower = forward - turn;

            // Keep the powers between -1 and 1 without changing the steering.
            double biggest = Math.max(1.0, Math.max(Math.abs(leftPower), Math.abs(rightPower)));
            leftPower  /= biggest;
            rightPower /= biggest;

            leftPower  *= MAX_DRIVE_SPEED;
            rightPower *= MAX_DRIVE_SPEED;

            if (gamepad1.left_bumper) {
                leftPower  *= SLOW_MODE_SPEED;
                rightPower *= SLOW_MODE_SPEED;
            }

            robot.drive(leftPower, rightPower);

            // ----- INTAKE -----
            boolean wantsFeed = gamepad1.right_trigger > 0.2;

            // While the shooter is speeding up, don't push a ball into the wheel.
            // (With a gate it's OK, because the gate stops the ball.)
            boolean okToFeed = robot.hasGate() || !robot.shooterIsOn || robot.shooterIsReady();
            boolean shootNow = wantsFeed && robot.shooterIsReady();

            // GATE: open only while you hold the trigger AND the wheel is up to
            // speed, or while backing a jammed ball out. Closed all other times.
            if (shootNow || robot.shooterIsClearing()) {
                robot.gateOpen();
            } else {
                robot.gateClose();
            }

            // Stop the intake for a moment while the arm swings open, so a ball
            // isn't pushing on the arm.
            if (shootNow && robot.hasGate() && !robot.gateIsOutOfTheWay()) okToFeed = false;

            if (robot.shooterIsClearing()) {
                robot.intakeOut();
            } else if (wantsFeed && okToFeed) {
                robot.intakeIn();
            } else if (gamepad1.left_trigger > 0.2) {
                robot.intakeOut();
            } else {
                robot.intakeStop();
            }

            // ----- SHOOTER -----
            if (gamepad1.a && !aWasPressed) robot.startShooter();
            if (gamepad1.b) robot.stopShooter();
            aWasPressed = gamepad1.a;

            // D-pad up = one step farther, D-pad down = one step closer
            if (gamepad1.dpad_up && !upWasPressed && step < distanceFeet.length - 1) {
                step++;
                robot.setShooterStep(step);
            }
            if (gamepad1.dpad_down && !downWasPressed && step > 0) {
                step--;
                robot.setShooterStep(step);
            }
            upWasPressed = gamepad1.dpad_up;
            downWasPressed = gamepad1.dpad_down;

            // Small bumps (only once per press, not every loop)
            if (gamepad1.y && !yWasPressed) robot.bumpShooter(+1);
            if (gamepad1.x && !xWasPressed) robot.bumpShooter(-1);
            yWasPressed = gamepad1.y;
            xWasPressed = gamepad1.x;

            robot.updateShooter();

            // ----- SCREEN INFO -----
            // Shooter distance goes first so it's at the top of the Driver Hub.
            telemetry.addLine("Code version: Jan 2 SERVO GATE");
            telemetry.addLine("SHOOTER: " + distanceFeet[step] + " FT   "
                    + String.format("power %.2f", robot.shooterPower));
            telemetry.addLine("[" + distanceBar(step, distanceFeet) + "]   D-pad up = farther, down = closer");
            telemetry.addLine();
            telemetry.addData("Drive power (L / R)", "%.2f / %.2f", leftPower, rightPower);
            telemetry.addData("Wheel encoders (L / R)", "%d / %d",
                    robot.leftDrive.getCurrentPosition(), robot.rightDrive.getCurrentPosition());
            telemetry.addData("Slow mode", gamepad1.left_bumper ? "ON" : "off");
            telemetry.addData("Shooter", robot.shooterIsReady() ? "READY, shoot!"
                    : robot.shooterIsOn ? "speeding up, wait..." : "off");
            telemetry.addData("Gate", robot.hasGate() ? "working"
                    : robot.gate != null ? "NOT SET, run Gate Setup" : "no \"gate\" servo in config");
            telemetry.addData("Shooter power (max " + RobotHardware.SHOOTER_MAX_POWER + ")", "%.2f",
                    robot.shooterPower);
            telemetry.update();
        }

        robot.stopAll();
    }

    /** Draws the distance line on the screen, e.g.  3ft  >4ft<  5ft  6ft */
    private String distanceBar(int step, int[] feet) {
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < feet.length; i++) {
            if (i == step) bar.append(" >").append(feet[i]).append("ft< ");
            else           bar.append("  ").append(feet[i]).append("ft  ");
        }
        return bar.toString();
    }
}
