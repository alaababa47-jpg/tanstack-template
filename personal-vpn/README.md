# Personal VPN — Android App + WireGuard Server

A private VPN that only you can access. Built on WireGuard (modern, fast, minimal).

---

## How it works

```
Your Phone (Android App)  ──encrypted──►  Your VPS (WireGuard Server)  ──►  Internet
```

Only your device has the private key, so only you can connect.

---

## Step 1 — Get a VPS

You need a cheap Linux server (~$5/month):

| Provider | Cheapest plan | Link |
|---|---|---|
| DigitalOcean | $4/mo (512 MB) | digitalocean.com |
| Hetzner | €3.29/mo (2 GB) | hetzner.com |
| Vultr | $2.50/mo (512 MB) | vultr.com |
| Linode/Akamai | $5/mo (1 GB) | linode.com |

Pick a location close to you. Ubuntu 22.04 LTS is recommended.

---

## Step 2 — Set up the VPN server

SSH into your VPS, then:

```bash
# Clone this repo (or just copy the server/ folder)
git clone <your-repo-url>
cd personal-vpn/server

# Run setup (installs Docker, starts WireGuard)
chmod +x setup.sh
sudo ./setup.sh
```

The script will:
- Install Docker
- Ask for your server IP and admin password
- Start the WireGuard server
- Open firewall ports (51820/udp for VPN, 51821/tcp for web UI)

After setup, open `http://YOUR_SERVER_IP:51821` in your browser.

---

## Step 3 — Create your client

1. Log in to the web UI (`http://YOUR_SERVER_IP:51821`)
2. Click **+ New Client**
3. Name it `my-phone`
4. Click **Create**

Then run on your server:

```bash
chmod +x get-android-config.sh
./get-android-config.sh
```

Copy the output values — you'll need them in the next step.

---

## Step 4 — Build the Android app

On your computer (needs Android Studio or JDK 17 + Android SDK):

```bash
cd personal-vpn/android

# 1. Fill in your credentials
nano app/src/main/java/com/personalvpn/app/VpnConfig.kt
#    Paste the values from get-android-config.sh

# 2. Build the APK
chmod +x build-apk.sh
./build-apk.sh
```

---

## Step 5 — Install on your phone

**Option A — USB cable (fastest):**
```bash
adb install app/build/outputs/apk/release/app-release.apk
```

**Option B — manual:**
1. Copy the APK file to your phone (USB, cloud, email)
2. On your phone: Settings → Security → Install unknown apps → enable for your file manager
3. Tap the APK to install

---

## Usage

Open the **Personal VPN** app → tap **Connect**.

The app will:
- Ask for VPN permission once (Android requirement)
- Connect to your server
- Show a green "Connected" status
- Display a key icon in your notification bar

Tap **Disconnect** to stop the VPN.

**Auto-connect on boot:** The app automatically reconnects when you restart your phone.

---

## Security

- Your **private key** is embedded in the APK — keep the APK file private
- The server only accepts connections from devices that have the matching private key
- All traffic is encrypted with ChaCha20 (WireGuard standard)
- No logs are kept

---

## Troubleshooting

| Problem | Fix |
|---|---|
| Can't connect | Check VPS firewall allows UDP 51820 |
| App crashes | Make sure VpnConfig.kt is filled in before building |
| Slow speed | Choose a VPS closer to your location |
| Web UI unreachable | Check VPS firewall allows TCP 51821 |

To check server logs:
```bash
cd server && docker compose logs -f
```
