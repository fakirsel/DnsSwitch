# DNS Switch

**English** | [Türkçe](README.tr.md)

Lightweight, zero-dependency Android app that automatically turns Android's built-in **Private DNS (DNS-over-TLS)** off on selected Wi-Fi networks or mobile data SIMs, and turns it back on everywhere else.

No VPN slot is used, no third-party libraries are bundled, and the app does **not** request the `INTERNET` permission.

---

## Why?

Android's native Private DNS is great for ad-blocking and privacy (`dns.adguard.com`, `one.one.one.one`, `dns.google`, `dns.quad9.net`, etc.), but it often breaks or conflicts with:
- **University / corporate / hotel Wi-Fi networks** (e.g. `eduroam` or captive portals that block port 853).
- **Home networks running Pi-hole or AdGuard Home**, where local DNS resolution is preferred.
- **Specific mobile data SIMs** (dual-SIM devices where one carrier/work SIM requires Private DNS off).

DNS Switch handles this automatically in the background without occupying Android's VPN slot.

---

## Features

- **Native Private DNS Control:** Toggles Android's system `private_dns_mode` and `private_dns_specifier` directly (no VPN icon, compatible with any VPN app).
- **Wi-Fi Network Rules:** Remembers Wi-Fi networks you connect to (or add SSIDs manually) and temporarily pauses Private DNS on selected networks.
- **Dual-SIM Mobile Data Rules:** Independently pause Private DNS for SIM 1 and/or SIM 2 when on mobile data.
- **Preset & Custom DNS Hosts:** Quick presets for AdGuard, Cloudflare, Google, and Quad9, or any custom DoT hostname.
- **Manual Toggle & Auto-Switch:** Use the main switch manually or enable background auto-switch (automatically resumes on boot).
- **History Log:** Keeps the last 30 DNS state changes locally.
- **Privacy First:** Zero external dependencies, zero analytics, **no `INTERNET` permission**.
- **Multi-language UI:** Automatically follows device language (English, Türkçe, Deutsch, Español) with manual override in Settings.
- **Themes:** Switch between **Nordic Slate**, **Obsidian**, and **Light** themes in Settings.

---

## Requirements

- **Android 12 or higher** (`minSdk = 31`, `targetSdk = 34`)
- A computer (or Shizuku/ADB) for a **one-time ADB permission grant**

---

## Setup

1. Install the APK on your Android device (or build from source in Android Studio).
2. Enable **USB Debugging** on your phone, connect it to a computer, and run this one-time command:

   ```bash
   adb shell pm grant com.example.dnsswitch android.permission.WRITE_SECURE_SETTINGS
   ```

3. Open **DNS Switch → Settings → Permissions** and grant the remaining Android permissions:
   - **Location + Background Location ("Allow all the time"):** Required by Android to read the current Wi-Fi SSID in the background.
   - **Phone State (optional):** Needed only to distinguish SIM 1 and SIM 2 on dual-SIM devices.
4. Turn on **Auto-switch** in Settings and add the Wi-Fi networks / mobile SIMs where Private DNS should stay off.

> **Note on Android's Saved Wi-Fi List:** Starting with Android 10, third-party apps cannot read the system's saved Wi-Fi list directly. DNS Switch records Wi-Fi networks as you connect to them under **Connected Wi-Fi Networks**, or lets you add any SSID manually.

---

## Permissions Explained

| Permission | Purpose |
| :--- | :--- |
| `WRITE_SECURE_SETTINGS` | Modifies Android's `private_dns_mode` and `private_dns_specifier` (granted once via ADB). |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` / `ACCESS_BACKGROUND_LOCATION` | Required by Android OS to read the active Wi-Fi SSID while running in the background. |
| `READ_PHONE_STATE` | Identifies the active data SIM slot (SIM 1 / SIM 2) for per-SIM rules. |
| `FOREGROUND_SERVICE` | Keeps the lightweight network listener alive in the background (no notification permission requested on Android 13+). |
| `RECEIVE_BOOT_COMPLETED` | Restarts auto-switch after a device reboot (only if enabled). |

No `INTERNET` permission is requested — the app never communicates over the network.

---

## Building from Source

1. Open the `DnsSwitch` folder in **Android Studio**.
2. Sync Gradle (JDK 17, Android SDK 34).
3. Run **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
