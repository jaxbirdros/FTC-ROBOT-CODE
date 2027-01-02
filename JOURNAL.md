# Robot journal

What changed on the robot, in the code and in the 3D prints. Newest is at the top.

**TESTED** means it was tried on the real robot. **NOT TESTED** means it hasn't been yet.

## Where the robot is now (Jan 2, 2027)

| Part | Now | Status |
|---|---|---|
| Code | `Jan 2 SERVO GATE` on the driver screen | NOT TESTED |
| Top drive speed | 100%, was 80% | NOT TESTED |
| 4 ft shot | 0.50 power | TESTED, hits the HIVE |
| Other shots, 1 to 6 ft | 0.32 to 0.62 power | NOT TESTED |
| Unjam when I press A | In the code | NOT TESTED |
| Servo gate | Being mounted, positions not set yet | NOT TESTED |
| Auto Right and Auto Left | Turn 90 degrees, drive straight, park | NOT TESTED |
| Shooter hood v4 | Designed, not printed yet | NOT TESTED |
| Size | Under 18 in after cutting the blue funnel | Measured |

**To do**
- Run **Gate Setup** to save the gate's closed and open positions.
- Print hood v4. Its lip is made for a funnel 3 mm thick, so measure the funnel first.
- Put a POLLEN against the flywheel, press A, and see if the wheel starts.
- Check that a POLLEN rolls up the funnel with the robot on the floor.
- Count the teeth on both shooter sprockets.
- Find out why the shooter's encoder reads 0, and check the right drive motor (port 0).

---

## Jan 2, 2027

### Servo gate (robot, code)
- The servo gate is back in. It sits outside the bent bar by the second tubing roller, and the arm swings sideways over the ramp to hold a POLLEN off the flywheel.
- The servo had no horn, so I found a round one that fits and drilled the printed arm to screw onto it.
- New **Gate Setup** program: swing the arm with the D-pad, press X to save closed and Y to save open. The positions stay on the robot, so there are no numbers to type in.
- Until both positions are saved, the code ignores the gate and backs the ball away from the wheel like before. The old guessed positions are gone, because they were for a different mount.
- When shooting, the intake now waits 0.35 s for the arm to swing open, so a ball isn't pushing on it.
- Version: `Jan 2 SERVO GATE`. NOT TESTED.

## Dec 29, 2026

### Faster driving (code)
- Raised the top drive speed from 80% to 100%, so the robot can drive up to 25% faster. Slow mode is the same speed as before.
- If it's too hard to control, lower `MAX_DRIVE_SPEED` in `MainTeleOp.java`.
- Version: `Dec 30 FAST DRIVE`. NOT TESTED.

### Shooter hood v4 (print)
- I printed v3 and it was too narrow. It squeezed the pollen hard at the bottom of the flywheel and barely touched it higher up.
- v4 is about half an inch wider, 3.46 in outside, to fit between the bars that are 3.5 in apart.
- It has three more rows of screw slots, and a lip that slides under the blue funnel and screws to it.
- The floor is thinner and lower, so the pollen gets about 0.15 in more room under the wheel.
- NOT TESTED, not printed yet.

### Funnel and servo gate (robot)
- The robot was a little over 18 in, so I cut the blue funnel. Now it's under 18 in.
- Dropped the printed funnel wings, because the bent metal bars already guide the balls in.
- A servo next to the flywheel would hit the wheel, so the servo gate is only a backup now.

### Full robot 3D model (design)
- Made a 3D model of the whole robot, about 100 parts and 17.9 x 17.9 in. Some sizes came from photos and could be about 1/2 in off.
- The flywheel may be spinning faster than it's made for, about 6,000 RPM at the 4 ft setting. That's an estimate, so wear safety glasses and stop if it wobbles.

## Dec 27 to 28, 2026

### Fixing the shooter stall (code)
- At the scrimmage, a POLLEN loaded before the match touched the flywheel and the motor couldn't start.
- Now pressing A runs the wheel and intake backward for 0.3 s, gives the wheel full power for 0.4 s, then goes to the shot power.
- The intake can't feed a ball until the screen says `READY`. The wheel also turns slowly backward when the shooter is off.
- Added code for an optional servo gate. It works fine with no servo plugged in.
- Versions: `Dec 28 UNJAM`, then `Dec 29 GATE`. NOT TESTED.

### Shooter hood v2 and v3 (print)
- The old hood was hard to line up and had to be taped on, and the seam in the floor made a bump.
- v2 got longer screw slots. v3 has a one-piece floor with no seam, and a side plate that lines up with four tabs.
- The motor's sprocket is bigger than the wheel's, so the wheel spins about twice as fast as the motor but starts with about half the torque.

## Dec 20 to 21, 2026

### Practice HIVE (print)
- Designed one HIVE cell at the official height and angle to practice shooting. It's 17 flat pieces that click together. NOT TESTED.

## Dec 19, 2026

### Found the right shooter power (code)
- Every shot went way too high, even at low speeds. The encoder reads 0, so the motor ran at full power.
- Switched to plain power, which doesn't need the encoder. **0.50 power hits the HIVE from about 4 ft. TESTED.**

| Version | Setting | What happened |
|---|---|---|
| (no name) | 1,500 to 2,270 RPM | Way too high |
| `Dec 19 RPM SLOW` | 400 to 900 RPM | Hit the roof |
| `Dec 19 SAFE` | 0.30 power at most | Too weak |
| `Dec 19 POWER 2` | 0.15 to 0.50 power | 0.50 hit from 4 ft |
| `Dec 19 4FT=0.50` | 0.32 to 0.62 power | Perfect from 4 ft |

### First drive test (robot, code)
- The right drive motor (port 0) didn't move. It's probably a wire or plug, so there is now a **Motor Test** to run one motor at a time.
- Lowered the top drive speed to 80%, and made the D-pad pick the shooting distance.
- Changed the four autos into two, **Auto Right** and **Auto Left**. NOT TESTED.

## Dec 17 to 18, 2026

### New code and shooter (code, print)
- Wrote new driving code and parking autos. Ports: 0 right drive, 1 left drive, 2 intake, 3 shooter.
- The code wouldn't build at first. The robot phone's clock was wrong, and the laptop's firewall was probably blocking it.
- Designed a new shooter hood that bolts to the bars. The launch angle went from 60 to 70 degrees, because the shots are only 3 to 6 ft.
- The first print was 1.5 in too wide. v1.6 fixed that and was used at the scrimmage.

## September to November 2026

This older code isn't in this repository.

- **Around Nov 14:** wrote the first tank drive, intake, shooter and auto code (`TetrixTankDrive.java`). The intake and shooter had direction problems.
- **Around Nov 8:** got servos moving with the gamepad. TESTED. Also wrote an AprilTag scanner. NOT TESTED.
- **Around Sep 20 to 28:** wrote the first servo code (`to.java`) and updated the hub firmware from 1.7.0 to 1.8.2.
