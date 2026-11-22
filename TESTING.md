# Testing Star Jar from a phone

## 1. Automatic checks (every push, no computer needed)
GitHub builds the app and runs 31 unit tests in the cloud (`.github/workflows/build.yml`):
- Repository rules: balance, wish vs saved wish, duplicates, deduct only when bought, decline costs nothing, not enough stars, ask-now, first-run seed
- PIN: set, verify, change, lock after 3 wrong tries
- Daily actions: child tap waits for parent, one tap per day, approve gives stars once, parent tick, "Not yet", day changes at midnight, and a check that the database upgrade matches what the app expects
- Goals: bonus paid once, counts only approved days from the start date, waiting taps don't count, lowering the target, child photo set/remove, and the second database upgrade check
Green tick = it builds and these rules hold. Red cross = open the run, copy the red error text, send it to Claude.

## 2. On your phone (about 10 minutes, after installing the APK)
Child mode
- [ ] Home shows 0 stars and an empty jar
- [ ] Shop shows 4 sample items; tapping one speaks its name and opens the card
- [ ] "I want this!" with too few stars saves it to My Wishes (heart badge + progress bar)
Parent mode
- [ ] Long-press the lock icon: asked to create a PIN, then confirm it; mismatch shows an error
- [ ] Give a star 3 times, then Child mode: jar shows 3, a star drops with a chime
- [ ] Ice cream (3 stars): "I want this!" -> Orders shows it -> Approve -> Mark as bought -> jar drops to 0, History shows +3 and -3
- [ ] Zoo trip wish: gets "Ask now!" only after 10 stars
- [ ] Add an item with a gallery photo and an Arabic name; edit it; delete it
- [ ] Wrong PIN 3 times: pad locks with a countdown
- [ ] Leave the app and come back: parent area is locked again
Language and layout
- [ ] Settings > العربية: everything flips right-to-left, Arabic names show, numbers pad stays normal
- [ ] Rotate the phone and use a small and a large font size: nothing is cut off
- [ ] Force-close and reopen: stars, items and orders are still there

## Daily actions (added in update 1)
IMPORTANT: install the new APK over the old one (do NOT uninstall), so you also test the database upgrade. Your stars and shop items should still be there.
- [ ] Child Home has a gold **My Day** button with 4 sample actions (brush teeth, make the bed, tidy toys, eat well)
- [ ] Tap **Done!** on one: it shows the hourglass "Waiting for Mum or Dad", and the star count does not change
- [ ] Tap Done! on the same action again: nothing extra happens
- [ ] Parent area > Daily actions: the tap appears under **To approve** (badge on the dashboard row). **Approve** gives the stars, **Not yet** lets the child try again
- [ ] Tick another action with the gold check: stars go up right away and the row shows a green tick
- [ ] Add, edit and delete an action (open it by tapping its name); try an Arabic name and 2 stars
- [ ] Switch to Arabic: My Day and Daily actions are right-to-left
- [ ] Next morning: all actions are un-ticked again

## Goals and child photo (added in update 2)
Install the new APK over the old one (do NOT uninstall). Your stars, items and actions should all still be there.
- [ ] Settings > Child's photo > Choose photo: pick a photo; it appears round next to the name on the child Home screen
- [ ] Remove photo: the friendly face comes back
- [ ] Parent area > Goals > Add goal: title, how many times (7), bonus stars (3), "What counts" = Brush teeth
- [ ] Child > My Day: the goal shows under "My Goals" with an empty progress bar
- [ ] Approve/tick Brush teeth on different days (or edit the goal to 1 time to test fast): progress moves, then "Goal reached!" and the bonus stars arrive once
- [ ] Add a goal with "Parent counts" and press the gold + button until it completes
- [ ] Edit a goal, then delete one; switch to Arabic and check right-to-left
