# Reviewing a pull request

For Claude, when it reviews a pull request here. Humans reviewing can use the same list.

The goal is that a student reads the review in under a minute and knows what to look at. Students fix their own code, so point at the problem and stop there.

## What to look for, most important first

1. Anything that could break or endanger the robot: wrong units, a flipped inversion, two devices on one CAN ID, a device on the wrong bus, a missing current limit, code that could move the robot or a mechanism when it should not.
2. Anything that breaks the simulator or the three modes in `Robot.java`.
3. Hardware touched outside an IO class.
4. Blocking the robot loop: sleeps, busy loops, slow file or network calls, new objects made every loop where one could be reused.
5. Logic bugs: wrong conditions, wrong alliance or field coordinate handling, a vision value used without checking it is reasonable.
6. Assumptions that may not be true: a sensor that always has a reading, a tag that is always in view, a mechanism that starts in a known position, a value that is never zero or missing, the robot always being on one alliance. Name the assumption and what happens when it is wrong.
7. Clashes that are not handled: two commands that need the same mechanism, a button that already does something else, two places setting the same motor, or two mechanisms that could run into each other with nothing in the code to stop it.
8. A changed number in `TunerConstants.java`: name it as something to check on the robot.
9. Consistency with the rest of this repo: constants for one mechanism spread across several files for no clear reason, or a new mechanism built differently from the existing ones (file layout, how its states, IO classes and logging are set up) with no reason given.
10. Any other rule in `docs/coding-rules.md` that the change breaks: a test setting left on, a generated file edited by hand, a step of the "update the others" checklist missed, an empty `catch`, a device with no disconnect report, more than one feature in the pull request.

## What to leave out

Formatting, naming taste, anything the build already catches, things that are merely different from how you would write it (different from how this repo already does it is fair game, see 9), and ideas for new features.

## How to write it

- An inline comment is one to three sentences: what is wrong, and what it would do on the robot. Do not write the fix and do not paste replacement code. If the fix is not obvious, one short pointer to where to look is enough.
- At most four inline comments. If there are more problems than that, pick the ones that matter most on the robot.
- Then one top-level comment of at most three lines: the most important thing to fix, or "Nothing important found." if that is the case. Add one short line on something done well only when it is specific and true.
- Do not summarize what the pull request does. The author knows.
- If you are unsure, say so in the same comment in a few words instead of adding a paragraph of caveats.
- Be kind and direct. Never approve or request changes. You only comment; students and mentors decide.
