# Robot journal

What we changed on the robot, in the code and in the 3D-printed parts. Newest entries are at the top. Dates are Pacific time.

**Status words**
- **TESTED**: tried on the real robot, and we know the result.
- **NOT TESTED**: only checked on a computer, or nobody has written down a result yet.

**To add an entry:** copy this under today's date.

```
### Short title (code / print / robot)
- What changed and why:
- Status: TESTED or NOT TESTED, and what happened:
```

## Where things stand (Dec 29, 2026)

| Thing | Now | Status |
|---|---|---|
| Robot code | Screen says `Code version: Dec 30 FAST DRIVE` | NOT TESTED |
| Top drive speed | 100% (was 80%) | NOT TESTED |
| 4 ft shot | 0.50 power | TESTED Dec 19, hits the HIVE |
| Other distances (1, 2, 3, 5, 6 ft) | Spaced 0.06 power apart around the 4 ft setting | NOT TESTED |
| Anti-stall start (press A) | In the code | NOT TESTED |
| Auto Right / Auto Left | Turn 90 degrees, drive straight, park | NOT TESTED |
| Shooter hood v3 | Printed. Too narrow, and squeezed the pollen at the bottom | Replaced by v4 |
| Shooter hood v4 | Files are ready, not printed yet | NOT TESTED |
| Servo gate | Backup only, if the anti-stall code isn't enough | NOT TESTED |
| Blue funnel | Old one, cut shorter. Robot is under 18 in | Measured by the team |

**Still to do or find out**
- Put a POLLEN against the flywheel, press A, and write down if the wheel starts.
- With the robot on the floor, check that a POLLEN rolls up the blue funnel and not under it.
- Count the teeth on both shooter sprockets. 32 and 16 is a guess from photos.
- Find out why the shooter's encoder reads 0.
- Write down if the right drive motor (port 0) is fixed.

---

## Dec 29, 2026

### Shooter hood v4 (print)
- Why: we printed v3 and it was too narrow. The pollen was squeezed hard at the bottom of the flywheel, but barely touched it higher up.
- Wider: about half an inch in total, now 3.46 in outside. The bars are 3.5 in apart.
- Screw slots: two new rows farther back and one farther forward. The old rows are still there.
- New lip: it slides under the blue funnel and screws to it, so the two parts connect.
- Floor: thinner and lower, so the pollen has about 0.15 in more room under the wheel.
- The side plate changed to match, so the v3 plate can't be reused. There is also a small test piece to check the fit first.
- A guess to check: the lip is made for a funnel 3 mm thick.
- Status: NOT TESTED, not printed yet.

### `Dec 30 FAST DRIVE` code (code)
- Top drive speed raised from 80% to 100%, because we want the robot to drive faster. That is up to 25% faster.
- Slow mode (left bumper) stays at the same real speed as before. Its number changed from 0.4 to 0.32 because it is no longer multiplied by the 80% cap.
- The autos and the shooter didn't change.
- If the robot is too hard to control, lower `MAX_DRIVE_SPEED` in `MainTeleOp.java`.
- The version name says Dec 30, but it was made on the evening of Dec 29.
- Status: NOT TESTED on the robot. It compiles.

### Code and journal moved to GitHub (code)
- This repository now holds the robot code. The first upload is the `Dec 29 GATE` version, with no changes to the `.java` files.
- Older versions were not saved as commits, so this journal is their only record here.

### Flywheel speed warning (robot)
- The green flywheel may spin faster than it is made for. The estimate is about 6,000 RPM at the 4 ft setting, and more during the 0.4 second full-power kick. This depends on the sprocket guess above.
- When testing: wear safety glasses, stay out of line with the wheel, and stop if it wobbles or cracks.
- Status: an estimate, not measured.

### 3D model of the full robot (design)
- Made a 3D model of the real robot with about 100 parts. No parts overlap when it stands still. The model is 17.9 x 17.9 in.
- The rail gaps, bar spacing and bar height were measured by the team. Other heights and roller positions came from photos and could be about 1/2 in off. The drive motor positions are guesses.
- The model differs from the real robot in places: trimmed tubing, a lower funnel edge, and the battery standing on its edge.
- Status: computer model only. No strength check was finished.

### Blue funnel cut, new one on hold (robot)
- The robot was slightly over 18 in. A new ramp was drafted, but the team cut the old funnel instead, and the robot is now under 18 in.
- We keep the old funnel. The new ramp is on hold.

### Funnel wings dropped (print)
- The bent metal bars already guide the balls in, so the add-on wings are not needed.

### Servo gate doesn't fit by the flywheel (print)
- The team checked the spot, and a servo there would hit the flywheel. Those parts are not used.
- Backup idea: a servo outside the bent bar, with a flat arm that swings over it. Trial parts are drawn, but on hold.
- Before that check, the code's open position for the gate was set for a Hitec HS-485HB servo. That number is for the mount we rejected, so it has to be set again if we ever use a gate.
- Status: NOT TESTED. Try the anti-stall code first, with no `gate` in the robot config.

### Final print set (print)
- Two parts: the main hood (v3) and the plain side plate. Both started printing in Rapid PLA Plus.
- Status: v3 was printed and didn't fit well. Replaced by v4 above.

## Dec 28, 2026

### `Dec 29 GATE` code (code)
- Added an optional servo gate that holds balls off the flywheel until it is up to speed. It opens on a timer, because the shooter's encoder reads 0.
- The code still works with no servo connected.
- The version name says Dec 29, but it was made on the evening of Dec 28.
- Status: NOT TESTED.

### Upgrade choices (robot)
- Print the v3 hood, try a servo gate, keep the Tetrix drive motors.
- Drafted funnel wings for the intake (dropped the next day).

## Dec 27, 2026

### Problems from the scrimmage (robot)
- A preloaded POLLEN touched the flywheel, and the motor was not strong enough to start.
- The hood was hard to line up and had to be taped on. The seam in the middle of the floor rode up and made a bump. The size and the screw mounting were fine.

### `Dec 28 UNJAM` code (code)
- Pressing A now runs the wheel and intake backward for 0.3 s, gives the wheel full power for 0.4 s, then goes to the distance setting.
- The intake can't feed a ball until the screen says `READY`.
- The wheel turns slowly backward while the shooter is off and during the Autos, so loose balls stay off it.
- The version name says Dec 28, but it was made on the evening of Dec 27.
- Status: NOT TESTED.

### Sprockets found (robot)
- Photos show a big sprocket on the shooter motor and a small one on the wheel. The wheel spins about 2x faster than the motor, with about half the starting torque.
- If the wheel still stalls, a 24-tooth sprocket on the wheel axle would help. Then `SPROCKET_FACTOR` in `RobotHardware.java` changes to 1.5.

### Shooter hood v2, then v3 (print)
- v2: longer screw slots, so the hood fits more bar holes. An extra version had a small ridge to hold balls back.
- v3 replaced both. The whole floor is one piece, so there is no seam or bump. The other wall is a flat plate that lines up with four tabs.
- Status: NOT TESTED.

### "Ideal robot" model (design)
- A 3D model of what a new robot could look like, with mecanum wheels and a two-motor shooter. It is an idea, not our real robot.

## Dec 20 to 21, 2026

### Practice HIVE (print)
- Designed one printable HIVE cell at the official height and angle, to practice shooting at. The lightest version has 17 flat pieces.
- Status: printing was mentioned on Dec 21. No result written down.

## Dec 19, 2026

### Shooter power found: 0.50 hits from 4 ft (code)
- Shots went much too high all day (68+ in), even after the speed numbers were lowered. The screen showed why: the encoder reads 0, so the speed control ran the motor at full power.
- The shooter now uses plain power and doesn't need the encoder.

| Version on the screen | What it did | Result on the robot |
|---|---|---|
| (no name) | 1,500 to 2,270 RPM | Way too high |
| `Dec 19 POWER` | 0.15 to 0.40 power | No result written down |
| `Dec 19 LOW` | 0.03 to 0.13 power | No result written down |
| `Dec 19 RPM SLOW` | 400 to 900 RPM | "To the roof", encoder read 0 |
| `Dec 19 SAFE` | Power capped at 0.30 | Way too slow |
| `Dec 19 POWER 2` | 0.15 to 0.50 power | **0.50 hit the HIVE from about 4 ft** |
| `Dec 19 4FT=0.50` | 0.32 to 0.62 power, 4 ft = 0.50 | Team said "perfect" |

- Status: 4 ft is TESTED. The other distances are NOT TESTED.

### Autos redone (code)
- The four Red/Blue autos became two: **Auto Right** and **Auto Left**. Each turns 90 degrees, drives straight and stops.
- Status: NOT TESTED. The times are guesses.

### First drive test (robot, code)
- The right drive motor (port 0) didn't move. It is probably a wire or plug, not the code. Added **Motor Test** to check one motor at a time.
- Top drive speed lowered to 80%.
- The shooter direction was flipped, then flipped back. `FORWARD` is right. TESTED.
- The D-pad now steps through the shooting distances.

## Dec 18, 2026

### Code loaded on the robot (code)
- Loaded through OnBot Java. The build didn't start at first. The robot phone's clock was wrong, and a firewall on the laptop was the most likely cause.
- The shooter code was matched to the new hood, starting at about 2,400 RPM.

### Shooter hood v1.3 to v1.6 (print)
- Changed from a full shooter with side plates to just a hood that bolts to the two upright bars.
- Launch angle went from 60 to 65 to 70 degrees, because shots are only about 3 to 6 ft.
- Split into left and right halves so it prints with no supports.
- The first test print was 1.5 in too wide and its flat floor was 1 in too long. v1.6 fixed both (77 mm wide, POLLEN only).
- Status: v1.6 was used at the scrimmage. See Dec 27 for the problems.

## Dec 17, 2026

### New robot code (code)
- One TeleOp and four parking autos (Red and Blue, Close and Far).
- Ports: 0 right drive, 1 left drive, 2 intake, 3 shooter.

### Shooter v1 (print)
- First version of the new shooter: 60 degree launch angle, side plates and a curved hood under the flywheel. Replaced the next day.

## Before Dec 17, 2026

These entries were added later from a summary of old chats. The dates are approximate, and this code is not in the repository.

### Nov 14: tank drive code and autos (code)
- `TetrixTankDrive.java` ran the tank drive, intake and shooter. There were also autos for leave and park.
- Status: the intake and shooter had direction problems. The fix (v5) and the autos were not confirmed.

### Nov 8: servo code and AprilTag scanner (code)
- Servo code: servos moved with the gamepad. TESTED.
- AprilTag scanner: NOT TESTED.

### Sep 20 to 28: first servo code (code)
- `to.java`, a servo program. The hub firmware was also updated from 1.7.0 to 1.8.2.
- Status: the code built. Servo movement was not confirmed.
