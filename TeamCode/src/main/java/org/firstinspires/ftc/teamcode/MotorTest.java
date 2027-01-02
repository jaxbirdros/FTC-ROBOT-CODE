package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

/**
 * MotorTest
 * ---------
 * Runs ONE motor at a time, so you can find a motor that isn't working.
 * Put the robot up on a box so the wheels are off the ground first!
 *
 *   Hold A  ->  port 0  rightDrive
 *   Hold B  ->  port 1  leftDrive
 *   Hold X  ->  port 2  intake
 *   Hold Y  ->  port 3  shooter
 *   Hold the LEFT BUMPER too to run it backward.
 * (The gate servo has its own OpMode, "Gate Setup".)
 *
 * The screen shows the power sent and the encoder count for each motor.
 * If the power says 0.50 but the motor doesn't move or make any sound,
 * the problem is the wire, the plug, or the motor, NOT the code.
 */
@TeleOp(name = "Motor Test", group = "Test")
public class MotorTest extends LinearOpMode {

    static final double TEST_POWER = 0.5;

    @Override
    public void runOpMode() {
        RobotHardware robot = new RobotHardware();
        robot.init(hardwareMap);
        // Plain power for the test, even for the shooter.
        robot.shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        telemetry.addLine("Wheels off the ground! Then press PLAY.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            double p = gamepad1.left_bumper ? -TEST_POWER : TEST_POWER;

            robot.rightDrive.setPower(gamepad1.a ? p : 0);
            robot.leftDrive.setPower(gamepad1.b ? p : 0);
            robot.intake.setPower(gamepad1.x ? p : 0);
            robot.shooter.setPower(gamepad1.y ? p : 0);

            telemetry.addLine("A=port0 right  B=port1 left  X=port2 intake  Y=port3 shooter");
            show("Port 0 rightDrive", robot.rightDrive);
            show("Port 1 leftDrive ", robot.leftDrive);
            show("Port 2 intake    ", robot.intake);
            show("Port 3 shooter   ", robot.shooter);
            telemetry.update();
        }
        robot.stopAll();
    }

    private void show(String label, DcMotor motor) {
        telemetry.addData(label, "power %.2f   encoder %d",
                motor.getPower(), motor.getCurrentPosition());
    }
}
