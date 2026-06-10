# ShadowText - Secure Peer-to-Peer Android Messenger and Voice Calls

ShadowText is a premium, decentralized messaging and voice calling application designed for activists, journalists, and anyone seeking high-grade, surveillance-resistant communication. 

Unlike traditional platforms, ShadowText operates with zero central servers. All messages and call signaling are synchronized directly between peer devices over encrypted, decentralized channels.

---

## Key Features

* Zero Central Servers: No registration, no telephone numbers, and no cloud storage. Your data never leaves your device unless sent directly to your contacts.
* Tor Onion Services: When online, all messages and call handshakes route securely through the Tor network, shielding your identity and relationship maps from metadata surveillance.
* Off-Grid Mesh Sync: If the internet goes down, ShadowText synchronizes messages locally via Bluetooth or local Wi-Fi Hotspots, keeping communication active in a crisis.
* Pitch-Black OLED Theme: A high-fidelity, monochromatic dark mode optimized for OLED screens and low-visibility stealth use.
* Private Groups and Mailbox De-clutter: Streamlined experience focusing purely on direct, secure messaging and calls.

---

## Premium P2P Voice Calling (WebRTC)

ShadowText features a fully integrated, peer-to-peer audio calling feature built on top of the official Google WebRTC SDK:

1. Shared-Element Scene Transitions: Contact avatars morph seamlessly from the conversation header directly into the call screen avatar, offering a smooth visual flow.
2. Notification Bar Alerts: Support for high-priority heads-up notifications containing custom Lift (Answer) and Hang up (Decline) buttons that bypass background launching blocks.
3. Incoming Call Privacy Lock: Displays redacted notifications ("Incoming Call - Secure Connection Dialing") on locked lockscreens, hiding the caller's name and avatar until the device is unlocked.
4. Call History Logs in Chat: Automatically formats and appends summary cards directly to the chat thread when calls end, indicating call direction, connection success, and exact talk duration:
   * Outgoing Call: Connected (2 min 14 sec)
   * Incoming Call: Connected (45 sec)
   * Missed Call
5. TURN Server Traversal: Configured with TURN servers to allow calls to connect seamlessly across cellular networks (4G/5G LTE) and symmetrical NAT firewalls.
6. Audio Echo Cancellation: Equipped with both hardware-level and software-level acoustic echo cancellation (AEC), noise suppression (NS), and automatic gain control (AGC) via WebRTC JavaAudioDeviceModule.

---

## System Architecture

ShadowText is structured as a multi-module Gradle project built on top of the Bramble framework:

* `:bramble-api`: Defines interfaces for cryptography, database storage, and P2P transport protocols.
* `:bramble-core`: Implements database management (H2 engine), encryption services, and background synchronization drivers.
* `:bramble-android`: Native Android integration layer for network connectivity, foreground services, and system wakes.
* `:shadowtext-core`: Messenger layer managing user accounts, message creation, disappearing chat policies, and calling handshakes.
* `:shadowtext-android`: Native Android frontend containing the user interface (Activities, Fragments, ViewModels) and WebRTC voice call pipeline.

### Call Signaling Architecture

P2P call establishment routes handshakes directly through the Tor/Mesh connection layer:
1. Caller starts outgoing call and transmits a securely formatted `__CALL_SIGNAL__` payload containing a WebRTC SDP Offer.
2. Callee intercepts signaling packet silently, triggers the incoming call notification with persistent ringing, and presents the calling screen.
3. Callee accepts the call, initiates the WebRTC JavaAudioDeviceModule (enabling echo cancellation and noise suppression), generates a local SDP Answer, and transmits it back.
4. Peers negotiate ICE candidates over the signaling pipeline to establish direct P2P audio streaming.

---

## Developer Setup and Compilation

### Prerequisites
- Android SDK (API level 34 support)
- Java Development Kit (JDK 17)

### Building the Project
Clone the repository:
```bash
git clone https://github.com/jaswanthsanjay88/ShadowText-Android.git
cd ShadowText-Android
```

To compile the debug version of the APK:
```powershell
.\gradlew assembleOfficialDebug
```
The compiled binary will be located at:
`shadowtext-android/build/outputs/apk/official/debug/shadowtext-android-official-debug.apk`

To install directly onto a connected test device:
```powershell
adb install -r shadowtext-android/build/outputs/apk/official/debug/shadowtext-android-official-debug.apk
```

---

## Contribution Guidelines

We welcome contributions from developers, security auditors, and UX designers. To contribute:

1. Fork the Repository: Create a personal fork of the repository and clone it locally.
2. Code Style: Adhere to standard Java code style conventions. Keep code changes modular and preserve existing comments.
3. Automated Checks: Run local compilation and verify unit tests pass before submitting changes.
4. Pull Requests: Submit pull requests describing the changes, testing steps, and security implications of the modifications.

---

## Project Resources
- GitHub Repository: [ShadowText-Android](https://github.com/jaswanthsanjay88/ShadowText-Android)
- Author/Developer Profile: [@jaswanthsanjay88](https://github.com/jaswanthsanjay88)
