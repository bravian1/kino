# Installing Kino with ADB

Kino is sideloaded — it is not on the Google Play Store. You install the APK with [Android Debug Bridge (adb)](https://developer.android.com/tools/adb).

You need:

- A built APK (`app/build/outputs/apk/debug/app-debug.apk` or `release/app-release.apk`)
- [Android platform-tools](https://developer.android.com/tools/releases/platform-tools) (`adb` on your PATH)
- **Developer options** and **USB debugging** enabled on the device

---

## Enable developer mode on your device

1. Open **Settings → About phone** (or **About device** on TV).
2. Tap **Build number** seven times until developer mode is enabled.
3. Open **Settings → Developer options**.
4. Turn on **USB debugging**.
5. For wireless install (Android 11+), also turn on **Wireless debugging**.

On **Android TV**, developer options are usually under **Settings → Device preferences → About → Build**, then **Settings → Device preferences → Developer options**.

---

## Install with a USB cable (recommended first time)

1. Connect the phone or TV to your computer with a USB cable.
2. On the device, accept the **Allow USB debugging?** prompt (check **Always allow** if offered).
3. Verify the connection:

```bash
adb devices
```

You should see your device listed as `device` (not `unauthorized`).

4. Install the APK (replace the path if yours differs):

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

- `-r` replaces an existing install (same app ID).
- For a debug build, use `app-debug.apk` instead.

5. Launch **Kino** from the app drawer or TV home screen.

### Multiple devices

List devices and target one explicitly:

```bash
adb devices
adb -s SERIAL_NUMBER install -r app/build/outputs/apk/release/app-release.apk
```

---

## Install over Wi‑Fi (wireless ADB)

Wireless install is handy for phones and essential for many TVs where USB is awkward.

### Option A — Android 11+ wireless debugging (recommended)

1. Connect phone and computer to the **same Wi‑Fi network**.
2. On the device: **Settings → Developer options → Wireless debugging** → turn **On**.
3. Tap **Wireless debugging → Pair device with pairing code**.
4. On your computer:

```bash
adb pair DEVICE_IP:PAIRING_PORT
```

Enter the **pairing code** shown on the device when prompted.

5. Then connect (use the port shown under **Wireless debugging**, often different from the pairing port):

```bash
adb connect DEVICE_IP:CONNECTION_PORT
adb devices
```

6. Install:

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

### Option B — Legacy TCP/IP (USB required once)

1. Connect via **USB** and confirm `adb devices` works.
2. Enable TCP mode on the device:

```bash
adb tcpip 5555
```

3. Find the device IP: **Settings → About → Status → IP address** (or your router’s client list).
4. Disconnect USB, then:

```bash
adb connect DEVICE_IP:5555
adb devices
adb install -r app/build/outputs/apk/release/app-release.apk
```

5. To disconnect later:

```bash
adb disconnect DEVICE_IP:5555
```

---

## After install

- **Phone:** You may need to allow **Install unknown apps** for the file manager or browser you used; with `adb install` this is usually not required.
- **TV:** Kino appears in the **Apps** row (leanback launcher). Use a D-pad or remote to open it.
- **Updates:** Run the same `adb install -r` command with a newer APK. Release builds signed with the same keystore install over the old version; a different signature requires uninstall first:

```bash
adb uninstall com.kino.app
adb install app/build/outputs/apk/release/app-release.apk
```

---

## Troubleshooting

| Problem | What to try |
|--------|-------------|
| `device unauthorized` | Unplug/replug USB; accept the debugging prompt on the device. |
| `no devices/emulators found` | Check cable, drivers (Windows), or `adb kill-server && adb start-server`. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Signatures differ — uninstall the old APK first, then reinstall. |
| Wireless `adb connect` fails | Same Wi‑Fi network; disable VPN; re-pair on Android 11+. |
| TV not listed | Use wireless debugging; some TVs only expose ADB over network. |

For build instructions and API keys, see the [README](../README.md).
