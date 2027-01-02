# FTC robot code (BIOBUZZ 2026-27)

This is the code for the robot: driving, intake, shooter and two parking autos. [JOURNAL.md](JOURNAL.md) says what changed, when, and what has been tested.

## What's in here

| File | What it does |
|---|---|
| `RobotHardware.java` | All motor setup in one place. Change directions and speeds here. |
| `MainTeleOp.java` | Driver-controlled code: drive, intake, shooter. |
| `MotorTest.java` | Runs one motor at a time, to find a motor or wire that isn't working. |
| `GateSetup.java` | Finds the gate servo's closed and open positions and saves them. |
| `ParkAutoBase.java` | The shared park plan both Autos use. Tune times here. |
| `AutoRight.java` | "Auto Right": turns **right**, then drives straight to park. |
| `AutoLeft.java` | "Auto Left": turns **left**, then drives straight to park. |

All files compiled with no errors against FTC SDK 12.0.0.

**Using OnBot Java?** Open the Control Hub's web page, go to OnBot Java, and upload each `.java` file into the `teamcode` folder (replace the old ones). Then press Build.

## Right drive motor not moving? (port 0)

If the left stick only moves the left wheels, and turning makes the left wheels spin slower, the code is sending power to the right side but the right motor isn't getting it.

1. Put the robot on a box, run **Motor Test**, and hold **A**. The screen should say `Port 0 rightDrive power 0.50`.
2. If it says 0.50 but the motor doesn't move or hum, it's hardware. Check that the motor power plug is pushed all the way into **motor port 0** on the Control Hub (not an encoder port).
3. Unplug the right motor and plug it into port 1, then hold **B**. If it now spins, port 0 or its plug is the problem. If it still doesn't spin, the wire or the motor is bad, so swap in a new cable first.
4. Put everything back in the right ports when done.

## 1. Put the files in your project

Copy the 7 `.java` files into your FTC project at
`TeamCode/src/main/java/org/firstinspires/ftc/teamcode/`
(the same folder as the sample OpModes). Then build and install with Android Studio.

## 2. Set up the Driver Station config

On the Driver Station: **Configure Robot**, then the Control Hub, then **Motors**. Name them exactly:

| Port | Name |
|---|---|
| 0 | `rightDrive` |
| 1 | `leftDrive` |
| 2 | `intake` |
| 3 | `shooter` |

Set port 3's motor type to match your 6000 RPM motor (for example "goBILDA 5203 series 1:1" or "REV HD Hex no gearbox"). Save.

## 3. TeleOp controls (gamepad 1)

| Control | Does |
|---|---|
| Left stick up/down | Drive forward/back (both sides of the robot together) |
| Right stick left/right | Turn (one side forward, the other backward) |
| Right trigger (hold) | Intake in |
| Left trigger (hold) | Intake out |
| A | Shooter on (press again to unjam) |
| B | Shooter off |
| Left bumper (hold) | Slow mode |
| D-pad up | Shoot farther, one step per press: 1 to 6 ft |
| D-pad down | Shoot closer, one step per press (starts at 4 ft) |
| Y / X | Bump shooter power up / down 0.02 |

When you press A, the wheel and intake back up for 0.3 s to push the ball off the wheel, the wheel gets full power for 0.4 s, then it goes to the distance power. The right trigger won't feed until the screen says `READY` (about 3 seconds).

**With the gate servo:** balls wait at the gate. Hold the right trigger, and once the screen says `READY` the gate swings open and the intake pushes the ball through. Let go and it closes.

**Setting up the gate** (once, takes a few minutes):

1. Plug the servo into **servo port 0**. In the config, go to **Servos** and name port 0 `gate`, type `Servo`.
2. Take the horn and arm off the servo. Run **Gate Setup** and press PLAY. The servo turns to the middle.
3. Push the horn on so the arm points straight along the bent bar, toward the flywheel. Put the horn screw in.
4. Hold D-pad up or down until the arm blocks the ball. Press **X** to save closed.
5. Hold the D-pad the other way until the arm is clear of the ball. Press **Y** to save open.
6. Hold **A** and **B** to check both spots. If the servo buzzes, it's pushing on something, so move it back a little and save again.

The positions are saved on the robot phone, so there is nothing to type and nothing to rebuild. Until both are saved, the gate is ignored and the code works as if there were no servo. Do the setup again if the horn comes off or the robot phone is swapped.

Without a gate, while the shooter is off, and while the Autos drive, the wheel turns slowly backward so a rolling POLLEN can't wedge under it. The numbers are in the ANTI-STALL part of `RobotHardware.java`. They are guesses until tested. Set `HOLD_BACK_POWER` to 0 to turn the slow backward spin off.

## 4. What the Autos score

In BIOBUZZ, Auto is 30 seconds. These Autos go for:

* **LEAVE, 3 points:** drive off the starting wall.
* **PARK, 5 points:** be parked in your **loading zone** when Auto ends.

(You can get another 5 points by parking in the loading zone again at the end of the match.)

The path is: turn 90 degrees in place (Auto Right turns right, Auto Left turns left), drive straight into the loading zone, stop. If the robot scrapes the wall while turning, set `FORWARD_FIRST_TIME` to about 0.3 in `ParkAutoBase.java`.

**Which Auto to pick:** choose **Auto Right** if your loading zone is to the right of where you start, and **Auto Left** if it is to the left.

## 5. Things you MUST test and tune (these are guesses)

1. **Drive direction** (`RobotHardware.java`): push the stick forward. If the robot goes backward or spins, swap `FORWARD`/`REVERSE` on `LEFT_DRIVE_DIRECTION` and `RIGHT_DRIVE_DIRECTION`.
2. **Intake / shooter direction** (`RobotHardware.java`): flip if they spin the wrong way.
3. **Shooter power** (`RobotHardware.java`, `POWER_SETTINGS`): the shooter's encoder reads 0 on the robot, so it uses plain power. The D-pad steps through 1 to 6 ft = 0.32 / 0.38 / 0.44 / 0.50 / 0.56 / 0.62 (4 ft = 0.50 is tested and hits the HIVE). Starts at 4 ft. Y/X nudge by 0.02, capped at 0.75 (`SHOOTER_MAX_POWER`). The top of the screen says `Code version: Jan 2 SERVO GATE` when this version is running.
4. **Auto times** (`ParkAutoBase.java`):
   * `FORWARD_FIRST_TIME`: optional scoot off the wall before turning (0 = none).
   * `TURN_TIME`: adjust until the turn is about 90 degrees.
   * `DRIVE_TIME` in `AutoRight.java` / `AutoLeft.java`: adjust until it stops inside the loading zone.
   * `START_DELAY`: wait before moving, so you don't crash into your partner.

Times change with battery charge, so tune with a charged battery, the same as you'll use at competition.

Always check your Auto against the official rules in the BIOBUZZ Competition Manual before an event.

## Collaborators

| Name | What they helped with | Quote |
|---|---|---|
| | | |
