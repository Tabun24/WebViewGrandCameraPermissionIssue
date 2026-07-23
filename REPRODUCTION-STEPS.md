# How to Reproduce the Bug on Android

## 📱 Prerequisites

- Android device or emulator with camera
- Android 7.0+ (API 24+)
- USB cable (for physical device) or configured emulator

---

## 🚀 Method 1: Using the Pre-Built Demo App (Recommended)

### Step 1: Install the App

**Option A: Build from source**
```bash
# Clone the repository
git clone https://github.com/YOUR_USERNAME/WebViewCameraPermissionBug.git
cd WebViewCameraPermissionBug

# Build and install
./gradlew installDebug

# Or build APK manually
./gradlew assembleDebug
# APK location: app/build/outputs/apk/debug/app-debug.apk
```

**Option B: Install pre-built APK** (if available)
```bash
adb install app-debug.apk
```

### Step 2: Launch the App

```bash
# Launch via ADB
adb shell am start -n com.example.webviewgrandcamerapermissionissue/.MainActivity

# Or manually: tap the app icon "WebView Permissions Bug Demo"
```

### Step 3: Run the Test

1. **Tap** "Test WebView Permissions Bug" button
2. **Wait** for the WebView to load (shows test page)
3. **Tap** "🚀 Run Full Automated Test" button
4. **Grant** camera permission when Android dialog appears:
   - Tap "While using the app" or "Allow"
5. **Observe** the results on screen

### Step 4: Identify the Bug

Look at the test results:

```
✅ STEP 1: Initial permission state = 'prompt' (correct)

✅ STEP 2: getUserMedia() succeeded 
   - Android dialog appeared
   - You clicked "Allow"
   - Camera worked

❌ STEP 3: Permission state = 'prompt' (BUG!)
   Expected: 'granted'
   Actual: 'prompt'

✅ STEP 4: getUserMedia() works again WITHOUT dialog
   (This proves permission IS granted)
```

**The Bug:** Step 3 shows `'prompt'` but should show `'granted'`

---

## 🔧 Method 2: Manual Step-by-Step Testing

### Step 1: Open the App
1. Launch "WebView Permissions Bug Demo"
2. Tap "Test WebView Permissions Bug"

### Step 2: Check Initial State
1. Tap "📋 Check Permission State" button
2. **Observe:** "Permission State: prompt ⚠️"
3. **Expected:** ✅ Correct (permission not decided yet)

### Step 3: Request Camera Access
1. Tap "📷 Request Camera Access" button
2. **Android permission dialog appears**
3. Tap "While using the app" or "Allow"
4. **Observe:** "✅ SUCCESS! Camera access granted"
5. **Camera briefly activates** (you may see preview)

### Step 4: Check State Again (BUG APPEARS HERE)
1. Tap "📋 Check Permission State" button again
2. **Observe:** "Permission State: prompt ⚠️"
3. **Expected:** Should show "Permission State: granted ✅"
4. **Actual:** Shows "prompt" ❌ **THIS IS THE BUG**

### Step 5: Verify Permission Is Actually Granted
1. Tap "📷 Request Camera Access" button again
2. **Observe:** 
   - ✅ No permission dialog appears
   - ✅ Camera works immediately
3. **Conclusion:** Permission IS granted (Android remembers it)

### The Contradiction
- `navigator.permissions.query()` says: "prompt" (not granted) ❌
- `getUserMedia()` behavior proves: permission IS granted ✅

---

## 📹 Method 3: Using Browser DevTools (Advanced)

### Step 1: Enable WebView Debugging

**On Device:**
1. Go to Settings → About Phone
2. Tap "Build Number" 7 times (enables Developer Options)
3. Go to Settings → Developer Options
4. Enable "USB Debugging"

**In the App:**
The demo app already has WebView debugging enabled:
```kotlin
WebView.setWebContentsDebuggingEnabled(true)
```

### Step 2: Connect Chrome DevTools

1. Connect device via USB
2. On computer, open Chrome browser
3. Go to `chrome://inspect`
4. Find your WebView under "Devices"
5. Click "inspect"

### Step 3: Reproduce in Console

**In Chrome DevTools Console:**

```javascript
// Step 1: Check initial state
navigator.permissions.query({ name: 'camera' })
  .then(result => console.log('Initial state:', result.state));
// Output: Initial state: prompt ✅

// Step 2: Request camera
navigator.mediaDevices.getUserMedia({ video: true })
  .then(stream => {
    console.log('Camera granted!');
    stream.getTracks().forEach(track => track.stop());
  })
  .catch(err => console.error('Error:', err));
// Grant permission in Android dialog

// Step 3: Check state again (BUG)
navigator.permissions.query({ name: 'camera' })
  .then(result => console.log('After grant:', result.state));
// Output: After grant: prompt ❌ (should be 'granted')

// Step 4: Try getUserMedia again
navigator.mediaDevices.getUserMedia({ video: true })
  .then(stream => {
    console.log('Works without dialog!');
    stream.getTracks().forEach(track => track.stop());
  });
// Works immediately (no dialog) ✅
```

---

## 🎥 Recording the Bug (For Bug Report)

### Option 1: Screen Recording via ADB

```bash
# Start recording
adb shell screenrecord /sdcard/webview_bug.mp4

# Now reproduce the bug on device
# Press Ctrl+C when done (max 180 seconds)

# Pull the video
adb pull /sdcard/webview_bug.mp4

# Clean up
adb shell rm /sdcard/webview_bug.mp4
```

### Option 2: Device Built-in Screen Recorder

**Most Android devices:**
1. Swipe down notification shade twice
2. Tap "Screen Recorder" tile
3. Tap "Start"
4. Reproduce the bug
5. Stop recording
6. Find video in Gallery/Photos

### Option 3: Screenshots

```bash
# Take screenshot
adb shell screencap -p /sdcard/bug_step3.png

# Pull screenshot
adb pull /sdcard/bug_step3.png

# Take screenshots at:
# - Step 2: After granting (getUserMedia success)
# - Step 3: Permission state shows 'prompt' (BUG)
# - Step 4: getUserMedia works without dialog
```

---

## 🧪 Testing Variations

### Test 1: After App Restart
1. Reproduce the bug once
2. Close the app completely
3. Reopen the app
4. Check permission state
5. **Result:** Still shows `'prompt'` (bug persists)

### Test 2: After Device Reboot
1. Reproduce the bug
2. Reboot device
3. Open app
4. Check permission state
5. **Result:** Still shows `'prompt'` (bug persists)

### Test 3: Microphone Permission
1. Change test to use microphone:
   ```javascript
   navigator.permissions.query({ name: 'microphone' })
   navigator.mediaDevices.getUserMedia({ audio: true })
   ```
2. **Result:** Same bug occurs with microphone

### Test 4: Denying Permission
1. Request camera permission
2. Tap "Deny" in Android dialog
3. Check permission state
4. **Result:** Correctly shows `'denied'` ✅ (this works)

---

## 📊 Expected vs Actual Results Table

| Step | Action | Expected | Actual | Status |
|------|--------|----------|--------|--------|
| 1 | Initial check | `state: 'prompt'` | `state: 'prompt'` | ✅ Correct |
| 2 | Request camera | Dialog shows | Dialog shows | ✅ Correct |
| 3 | Grant permission | - | - | ✅ Correct |
| 4 | getUserMedia works | Camera works | Camera works | ✅ Correct |
| 5 | Check state | `state: 'granted'` | `state: 'prompt'` | ❌ **BUG** |
| 6 | Request again | No dialog | No dialog | ✅ Correct |

**The bug is at Step 5** - permission state should be `'granted'` but returns `'prompt'`

---

## 🔍 Verification Checklist

Before reporting, verify:

- [ ] Bug reproduces on your device
- [ ] Android version noted (Settings → About Phone)
- [ ] Device model noted
- [ ] WebView version checked:
  ```bash
  adb shell dumpsys webview
  # Or: Settings → Apps → Android System WebView
  ```
- [ ] Screenshots/video captured
- [ ] Bug reproduces after app restart
- [ ] Bug reproduces on clean install

---

## 🐛 Common Issues During Reproduction

### Issue: Permission dialog doesn't appear
**Solution:** Check native permission isn't already granted
```bash
# Revoke permission
adb shell pm revoke com.example.webviewgrandcamerapermissionissue android.permission.CAMERA

# Or uninstall/reinstall app
adb uninstall com.example.webviewgrandcamerapermissionissue
./gradlew installDebug
```

### Issue: "Page not found" in WebView
**Solution:** HTML file missing from assets
```bash
# Verify file exists
ls app/src/main/assets/webview-permissions-bug-test.html

# Rebuild if missing
./gradlew clean assembleDebug
```

### Issue: WebView doesn't load
**Solution:** Check JavaScript is enabled (already enabled in demo app)

### Issue: Can't connect Chrome DevTools
**Solution:** 
1. Check USB debugging is enabled
2. Accept "Allow USB debugging" on device
3. Ensure WebView debugging is enabled in app

---

## 📱 Testing on Multiple Devices

Reproduce on various devices to show consistency:

### Test Matrix

| Device | Android Version | WebView Version | Bug Present? |
|--------|-----------------|-----------------|--------------|
| Pixel 8 | Android 14 | [version] | ✅ Yes |
| Samsung Galaxy S23 | Android 14 | [version] | ✅ Yes |
| Emulator | Android 13 | [version] | ✅ Yes |
| [Your device] | [version] | [version] | ? |

Fill in this table for your bug report.

---

## 🎯 Quick Reproduction (30 seconds)

1. Install app → Launch → Tap "Test WebView Permissions Bug"
2. Tap "🚀 Run Full Automated Test"
3. Grant permission when asked
4. **Observe Step 3:** Shows `'prompt'` instead of `'granted'` ❌
5. **Observe Step 4:** Camera works without dialog ✅

**Done!** Bug reproduced.

---

## 📋 Data to Collect

For bug report, collect:

```bash
# Device info
adb shell getprop ro.product.model
adb shell getprop ro.build.version.release
adb shell getprop ro.build.version.sdk

# WebView version
adb shell dumpsys webview

# Take screenshots
adb shell screencap -p /sdcard/step3_bug.png
adb pull /sdcard/step3_bug.png

# Or use screen recording
adb shell screenrecord /sdcard/bug_demo.mp4
# (reproduce bug)
# Ctrl+C to stop
adb pull /sdcard/bug_demo.mp4
```

---

## 🔗 Next Steps

After reproducing:
1. ✅ Confirm bug is present
2. 📸 Capture screenshots/video
3. 📝 Fill in bug report template
4. 🚀 Submit to Chromium Bug Tracker
5. 🔗 Add bug ID to your repository README

---

## ❓ Need Help?

If you can't reproduce:
1. Check you're using the correct test app
2. Verify camera permission is NOT already granted
3. Check Android version is 7.0+
4. Try on emulator instead of physical device
5. Check WebView is up to date

If you can reproduce but need clarification:
- Re-read the "Expected vs Actual" section
- The bug is specifically at Step 5 (permission state check)
- The contradiction is key: state says 'prompt' but camera works
