# Screen Pet

A small Android app that puts a cute interactive pet on your screen.

## Download
**[⬇ Download ScreenPet.apk](https://github.com/xdguyissocoo/screen-pet/releases/latest/download/ScreenPet.apk)**

(Also available on the [Releases page](https://github.com/xdguyissocoo/screen-pet/releases).)

## Features
- **Built-in pets**: Blob, Cat, Ghost, Bunny, Penguin (animated, with blinking/bobbing).
- **Upload your own**: pick any image from your phone to use as your pet.
- **Draw your own**: built-in drawing canvas to sketch a custom pet.
- **Interactive**: tap the pet to make it hop and talk; drag it anywhere on screen.
- **Customizable**: name, size, wander speed, toggle wandering and random messages.
- **Overlay pet**: runs as a foreground service with a notification so you can stop it anytime.
- **Hacker Mode** (new): type "Linuxer" to activate a terminal interface where you can run simulated Linux commands.

## Install
1. Download `ScreenPet.apk` on your Android device.
2. Open it and allow installation from unknown sources if prompted.
3. Open Screen Pet, pick/draw/upload a pet, then tap **Start pet**.
4. Grant the "Display over other apps" permission when asked.

## Hacker Mode
1. Make sure the pet is running.
2. Press and hold the pet, or open the app and type "Linuxer" in the dialog.
3. The pet will turn into a hacker interface 🔓
4. Type commands like:
   - `cat <path>` - read a file from the app's private storage
   - `ls` - list files in the app folder
   - `echo "text"` - display text
   - `pkg install <pkgname>` - simulate package installation
   - `mkdir <dirname>` - create a directory
   - `rm <filename>` - delete a file
   - `help` - show available commands
   - `clear` - clear the terminal

## Build from source
Requires: `aapt2`, `javac` (JDK 8+), `d8`, `apksigner`, `zip`, `keytool`, and an Android platform JAR (`android-33`).

```sh
# place android.jar at libs/android-33-ext5/android.jar
./build.sh
```

The signed APK is written to `ScreenPet.apk`.

## Permissions
- `SYSTEM_ALERT_WINDOW` – to show the pet over other apps.
- `FOREGROUND_SERVICE` / `POST_NOTIFICATIONS` – to keep the pet running with a dismissible notification.
- `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` – to pick an image for a custom pet.
- `RECEIVE_BOOT_COMPLETED` – to (optionally) bring the pet back after reboot when it was running.

## Notes
- The pet is rendered natively (no webview) with simple frame animation.
- Custom drawings/images are stored locally in the app's private storage.
- Hacker mode commands are simulated - they modify the app's local files but don't access the whole phone system.
