# Testing Star Jar from a phone

## 1. Automatic checks (every push, no computer needed)
GitHub builds the app and runs 13 unit tests in the cloud (`.github/workflows/build.yml`):
- Repository rules: balance, wish vs saved wish, duplicates, deduct only when bought, decline costs nothing, not enough stars, ask-now, first-run seed
- PIN: set, verify, change, lock after 3 wrong tries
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
