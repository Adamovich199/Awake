# Awake for iOS — Free Apple ID Test Build (`free-demo` branch)

This branch strips out `FamilyControls`, `DeviceActivity`, `ManagedSettings`, and `App Groups` so you can install **Awake** directly onto your **iPhone 15 Pro Max** using a **Mac + free Apple ID (Personal Team)** — no \$99 developer fee required.

> For full automatic per-app Screen Time API tracking (paid Apple Developer Program), switch to the `main` branch.

## Install on Your iPhone 15 Pro Max (5 Minutes)

```bash
git clone -b free-demo https://github.com/Adamovich199/Awake.git
cd Awake/ios
brew install xcodegen   # skip if already installed
xcodegen generate
open Awake.xcodeproj
```

1. In Xcode, click the **Awake** project → **AwakeApp** target → **Signing & Capabilities**.
2. Set **Team** to your **Personal Team** (your free Apple ID). Change Bundle Identifier if Xcode says it's taken (e.g., `com.yourname.awake.demo`).
3. Plug your **iPhone 15 Pro Max** into your Mac via USB-C and select it at the top of Xcode.
4. On your iPhone, turn on **Developer Mode** (*Settings → Privacy & Security → Developer Mode*) if prompted, then press **Run (▶)** in Xcode.
5. On first launch, if iOS says *"Untrusted Developer"*, go to *Settings → General → VPN & Device Management* and tap **Trust**.

> Free Apple ID builds expire every **7 days** — just reconnect to your Mac and press **Run (▶)** again to refresh.
