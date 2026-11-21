# Star Jar (Android, Kotlin + Jetpack Compose + Room)

A reward app for children aged 3-5, run by their parents. The parent gives a star
whenever the child does something good. The child spends stars in a picture shop;
the parent buys the item offline and confirms it in the app. Nothing is purchased
for real and nothing leaves the phone (the app has no INTERNET permission).

## Open and run
1. Install Android Studio (current stable).
2. File > Open > select this `StarJar` folder, let Gradle sync (Studio creates the Gradle wrapper).
3. Run on a phone or emulator (Android 7.0+, API 24).
4. Rename the package `com.example.starjar` and the applicationId to your own before publishing.

NOTE: this code was written without being compiled or run. Expect a small number of
build errors or version tweaks on first sync; fix them as Studio points them out.
Plugin and library versions in the Gradle files are fixed numbers: update to the latest stable.

## Features
Child mode (no reading needed)
- Star jar with a falling-star animation and chime when a new star arrives
- Shop of picture cards, tap to hear the name read aloud (phone text-to-speech)
- "I want this!" sends a request to the parent if affordable, otherwise saves it to My Wishes with a progress bar
- My Wishes: "Ask now!" appears when enough stars are collected
- Hidden parent entry: long-press the lock icon (top corner)

Parent mode (PIN)
- First visit asks you to create a 4-digit PIN (stored only as a salted hash; locks after 3 wrong tries)
- Give a star in one tap, with optional quick reason
- Orders: Approve / Decline, then "Mark as bought" (stars are deducted only here)
- Shop items: add / edit / delete, photo from gallery or built-in icon, Arabic + English names
- History of stars given and spent; Settings: child name, language (English / Arabic), change PIN
- Parent area re-locks when you leave the app

Arabic and English, with right-to-left layout handled automatically.

## Structure
- data/: Room entities, DAOs, database, repository (all rules live in StarRepository), photo copy helper
- security/PinStore.kt: PIN hashing and lockout
- ui/: one file per screen, AppNav.kt (navigation), StarJar.kt (animated jar), AppViewModel.kt

## Known gaps (good next steps)
- Default launcher icon; no custom app icon or fonts yet
- Photos from the gallery ignore camera rotation (EXIF)
- One child only; no backup or sync between devices
- Stars given in a language keep the reason text in that language
- No automated tests yet
