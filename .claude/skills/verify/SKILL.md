---
name: verify
description: Check a change in this repo actually works before calling it done
---

Try to break the change, don't just confirm it.

## Steps

1. `export JAVA_HOME=$(/usr/libexec/java_home -v 17)`
2. `./gradlew :TeamCode:assembleDebug`
3. there are no unit tests here, so a passing build only shows it compiles. say that.
4. read the diff for device names that don't match the config, and motors or servos that could run into a hard stop.

## Report

- what you ran and what it printed
- what you could not test: anything that needs the robot: motor directions, tuning, sensors, installs, how it actually drives or shoots
