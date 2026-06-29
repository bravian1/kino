# Installing Kino

Kino is sideloaded — it is not on the Google Play Store. You need a built APK:

- `app/build/outputs/apk/release/app-release.apk` (recommended for sharing)
- `app/build/outputs/apk/debug/app-debug.apk` (for development)

There are two ways to install: **copy the APK to your device** (easiest for most people) or use **ADB** from a computer (handy for Android TV and repeat installs).

---

## Option 1 — Copy the APK to your phone (no computer skills required)

Send the APK to your device however you normally move files — USB cable file transfer, Bluetooth, **Xender**, **ShareIt**, WhatsApp/Telegram (to yourself), Google Drive, email attachment, etc.

1. Get `app-release.apk` onto your phone or tablet.
2. Open the APK with your **Files** app (or tap the download/notification).
3. If Android asks, allow installs from that app:
   - **Settings → Security → Install unknown apps** (wording varies by device)
   - Enable it for your file manager, browser, or Xender — whichever opened the APK
4. Tap **Install**, then open **Kino** from the app drawer.

This works the same on most Android phones and tablets. No `adb`, no developer options required.

### Updates

Download or receive the newer APK and install again. If Android blocks the update (different signing key), uninstall the old Kino first, then install the new APK.

---

## Option 2 — Install with ADB (computer → device)

[Android Debug Bridge (adb)](https://developer.android.com/tools/adb) installs the APK from your computer. Useful for developers, repeat installs, and many **Android TV** devices where manual file transfer is awkward.

You need:

- [Android platform-tools](https://developer.android.com/tools/releases/platform-tools) (`adb` on your PATH)
- **Developer options** and **USB debugging** enabled on the device

### Enable developer mode

1. Open **Settings → About phone** (or **About device** on TV).
2. Tap **Build number** seven times until developer mode is enabled.
3. Open **Settings → Developer options**.
4. Turn on **USB debugging**.
5. For wireless install (Android 11+), also turn on **Wireless debugging**.

On **Android TV**, developer options are usually under **Settings → Device preferences → About → Build**, then **Settings → Device preferences → Developer options**.

### Install with a USB cable (recommended first time for ADB)

1. Connect the phone or TV to your computer with a USB cable.
2. On the device, accept the **Allow USB debugging?** prompt (check **Always allow** if offered).
3. Verify the connection:

```bash
adb devices
```

You should see your device listed as `device` (not `unauthorized`).

4. Install the APK:

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

- `-r` replaces an existing install (same app ID).
- For a debug build, use `app-debug.apk` instead.

5. Launch **Kino** from the app drawer or TV home screen.

#### Multiple devices

```bash
adb devices
adb -s SERIAL_NUMBER install -r app/build/outputs/apk/release/app-release.apk
```

### Install over Wi‑Fi (wireless ADB)

Wireless install is handy for phones and essential for many TVs where USB is awkward.

#### Option A — Android 11+ wireless debugging (recommended)

1. Connect phone and computer to the **same Wi‑Fi network**.
2. On the device: **Settings → Developer options → Wireless debugging** → turn **On**.
3. Tap **Wireless debugging → Pair device with pairing code**.
4. On your computer:

```bash
adb pair DEVICE_IP:PAIRING_PORT
```

Enter the **pairing code** shown on the device when prompted.

5. Then connect (use the port shown under **Wireless debugging**):

```bash
adb connect DEVICE_IP:CONNECTION_PORT
adb devices
adb install -r app/build/outputs/apk/release/app-release.apk
```

#### Option B — Legacy TCP/IP (USB required once)

1. Connect via **USB** and confirm `adb devices` works.
2. Run `adb tcpip 5555`
3. Find the device IP in **Settings → About → Status**.
4. Disconnect USB, then:

```bash
adb connect DEVICE_IP:5555
adb install -r app/build/outputs/apk/release/app-release.apk
```

---

## After install

- **Phone / tablet:** If you used manual transfer, you only need **Install unknown apps** enabled for the app that opened the APK.
- **TV:** Kino appears in the **Apps** row (leanback launcher). Use a D-pad or remote to open it. ADB or a USB drive / file manager on TV also works if your device supports it.
- **Updates (ADB):** `adb install -r` with a newer APK. Different signature? Uninstall first:

```bash
adb uninstall com.kino.app
adb install app/build/outputs/apk/release/app-release.apk
```

---

## Troubleshooting

| Problem | What to try |
|--------|-------------|
| “App not installed” (manual) | Uninstall old Kino first; ensure the APK downloaded fully; enable **Install unknown apps** for your file app. |
| `device unauthorized` (ADB) | Unplug/replug USB; accept the debugging prompt on the device. |
| `no devices/emulators found` (ADB) | Check cable, drivers (Windows), or `adb kill-server && adb start-server`. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` (ADB) | Signatures differ — uninstall the old APK first, then reinstall. |
| Wireless `adb connect` fails | Same Wi‑Fi network; disable VPN; re-pair on Android 11+. |
| TV not listed (ADB) | Use wireless debugging; some TVs only expose ADB over network. |

For build instructions and API keys, see the [README](../README.md).
