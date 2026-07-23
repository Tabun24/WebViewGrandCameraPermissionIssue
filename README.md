# Android WebView Permissions API Bug Demo

This Android app demonstrates a bug in Android WebView where `navigator.permissions.query()` returns incorrect permission state after granting camera permission via `PermissionRequest.grant()`.

## 🐛 The Bug

### What's Broken?

After granting camera/microphone permission through Android's WebView permission system, the JavaScript Permissions API (`navigator.permissions.query()`) **incorrectly** reports the permission state as `'prompt'` instead of `'granted'`.

### Expected vs Actual Behavior

| Step | Expected | Actual (Bug) |
|------|----------|--------------|
| 1. Check initial permission | `state: 'prompt'` ✅ | `state: 'prompt'` ✅ |
| 2. Call `getUserMedia()` | Permission dialog shows ✅ | Permission dialog shows ✅ |
| 3. User grants permission | - | - |
| 4. `getUserMedia()` works | Camera works ✅ | Camera works ✅ |
| 5. Check permission again | `state: 'granted'` ✅ | `state: 'prompt'` ❌ **BUG** |

### The Contradiction

- ✅ `getUserMedia()` works without showing dialog again (proves permission IS granted)
- ❌ `navigator.permissions.query()` says permission is NOT granted (`state: 'prompt'`)

## 🎯 Impact

This bug breaks web applications that:
- Check permission state before using camera/microphone
- Use barcode/QR code scanners
- Implement conditional UI based on permission state
- Follow the Permissions API standard

### Real-World Examples
- SAP BarcodeScanner library
- Web-based QR code scanners
- Video chat applications
- Any web app using Permissions API for camera/microphone

## 📱 How to Reproduce

### Prerequisites
- Android device or emulator with camera
- Android 7+ (API 24+)

### Steps

1. **Clone and run this app:**
   ```bash
   git clone https://github.com/YOUR_USERNAME/WebViewCameraPermissionBug.git
   cd WebViewCameraPermissionBug
   ./gradlew installDebug
   ```

2. **Launch the app** and tap "Test WebView Permissions Bug"

3. **Run the automated test:**
   - Tap "🚀 Run Full Automated Test" button
   - Grant camera permission when prompted
   - Observe the logs

4. **See the bug:**
   - Step 2: `getUserMedia()` succeeds - camera granted ✅
   - Step 3: `navigator.permissions.query()` returns `'prompt'` ❌ (should be `'granted'`)
   - Step 4: `getUserMedia()` works again without dialog (proves permission is granted)

### Expected Result
After step 2, `navigator.permissions.query({ name: 'camera' })` should return `{ state: 'granted' }`

### Actual Result
`navigator.permissions.query({ name: 'camera' })` returns `{ state: 'prompt' }` even though permission is granted

## 🔍 Technical Details

### Root Cause

Android WebView has two separate permission systems that don't communicate:

1. **`PermissionRequest.grant()`** - Native Android WebView permission system
   - Controls whether `getUserMedia()` can access camera/microphone
   - Works correctly ✅

2. **`navigator.permissions.query()`** - JavaScript Permissions API
   - Should reflect the granted state
   - **Does NOT update after `request.grant()`** ❌

### Code Demonstrating the Bug

```kotlin
override fun onPermissionRequest(request: PermissionRequest) {
    // Grant camera permission
    request.grant(request.resources)
    
    // BUG: JavaScript's navigator.permissions.query() 
    // will still return state: 'prompt' instead of 'granted'
}
```

```javascript
// In WebView JavaScript:
navigator.permissions.query({ name: 'camera' }).then(result => {
    console.log(result.state); 
    // BUG: Returns 'prompt' even after grant() was called
});
```

### Comparison: Chrome Browser vs WebView

| Platform | `navigator.permissions.query()` after grant |
|----------|---------------------------------------------|
| Chrome Browser (Desktop/Mobile) | ✅ Returns `'granted'` (correct) |
| Android WebView | ❌ Returns `'prompt'` (bug) |

## 📂 Project Structure

```
app/src/main/
├── java/.../
│   ├── MainActivity.kt              # Entry point with "Test" button
│   └── WebViewTestActivity.kt      # WebView with permission handling
├── assets/
│   └── webview-permissions-bug-test.html  # Interactive test page
└── AndroidManifest.xml              # Camera permissions declared
```

### Key Files

- **WebViewTestActivity.kt** - Minimal WebView implementation showing the bug
  - Handles `onPermissionRequest()` 
  - Calls `request.grant()` when user grants permission
  - Loads test HTML page

- **webview-permissions-bug-test.html** - Interactive test page
  - Checks permission state with `navigator.permissions.query()`
  - Requests camera with `getUserMedia()`
  - Shows the contradiction between the two APIs
  - Automated test runner

## 🧪 Test Page Features

The included HTML test page provides:

- ✅ Step-by-step manual testing
- ✅ Automated test runner
- ✅ Real-time permission state display
- ✅ Browser/WebView detection
- ✅ Detailed logging
- ✅ Bug report template

## 🔧 Workaround

Until Google fixes this WebView bug, web applications should:

**Option 1:** Don't use `navigator.permissions.query()` in WebView
```javascript
// Just call getUserMedia directly
navigator.mediaDevices.getUserMedia({ video: true })
    .then(stream => /* use camera */)
    .catch(error => /* handle denial */);
```

**Option 2:** Polyfill the Permissions API (Android app side)
```kotlin
// Inject JavaScript to fix the Permissions API
val script = """
    navigator.permissions.query = function(descriptor) {
        // Return 'granted' if we've granted it via request.grant()
        return Promise.resolve({ state: 'granted' });
    };
"""
webView.evaluateJavascript(script, null)
```

See the main SAP Mobile Start app for a complete polyfill implementation.

## 📋 Report to Google

This bug should be reported to Google's Chromium bug tracker:

**Where:** https://bugs.chromium.org/p/chromium/issues/list  
**Component:** `Mobile > WebView > WebView-Permissions`

**Title:**
```
Android WebView: navigator.permissions.query() doesn't reflect state after PermissionRequest.grant()
```

**Steps to reproduce:**
1. Clone this repository: [GitHub link]
2. Run the app and tap "Test WebView Permissions Bug"
3. Grant camera permission when prompted
4. Observe that `navigator.permissions.query({ name: 'camera' })` returns `'prompt'` instead of `'granted'`

## 🏗️ Building

```bash
# Clone the repository
git clone https://github.com/YOUR_USERNAME/WebViewCameraPermissionBug.git
cd WebViewCameraPermissionBug

# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Run on device
adb shell am start -n com.example.webviewgrandcamerapermissionissue/.MainActivity
```

## 📱 Requirements

- **Android Studio:** Arctic Fox or later
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 35 (Android 15)
- **Kotlin:** 1.9+
- **Compose:** Material 3

## 📄 License

This project is released as public domain for the purpose of demonstrating the bug to Google/Android team.

## 🤝 Contributing

This is a minimal bug reproduction case. To contribute:

1. Keep the app minimal and focused on demonstrating the bug
2. Don't add fixes/workarounds to this repo (it's meant to show the bug)
3. Add clarifications or better test cases via PRs

## 📞 Contact

For questions about this bug reproduction:
- Open an issue in this repository
- Reference this repo in Chromium bug tracker

---

**Note:** This repository is specifically created to demonstrate a platform bug in Android WebView. It is not a production-ready application.
