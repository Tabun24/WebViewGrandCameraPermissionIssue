# Bug Report Checklist

Before submitting to Chromium Bug Tracker, gather this information:

## ✅ Required Information

### 1. Your Environment
- [ ] Android OS version (e.g., Android 14, Android 13)
- [ ] Device model (e.g., Pixel 8, Samsung Galaxy S23, Emulator)
- [ ] WebView version (get from `chrome://version` loaded in WebView)

**How to get WebView version:**
1. In your test app, add this to the HTML:
   ```javascript
   navigator.userAgent
   ```
2. Or check: Settings → Apps → Android System WebView → Version

### 2. GitHub Repository Setup
- [ ] Create public GitHub repository
- [ ] Push your WebViewGrandCameraPermissionIssue project
- [ ] Verify README.md is clear and complete
- [ ] Add MIT or Public Domain license
- [ ] Test that someone else can clone and reproduce

### 3. Test the Bug
- [ ] Run the automated test on your device
- [ ] Take screenshots showing:
  - Step 3: Permission state shows 'prompt' (bug)
  - Step 4: getUserMedia() works without dialog (proof)
- [ ] Record screen video (optional but helpful)

### 4. Verify It's Not Fixed
- [ ] Update Android System WebView to latest version
- [ ] Test again to confirm bug still exists

## 📤 Submission Steps

### Step 1: Sign In to Chromium Bug Tracker
1. Go to https://bugs.chromium.org/
2. Sign in with Google account
3. Click "New Issue"

### Step 2: Fill Out Bug Report

**Component:** `Mobile > WebView`

**Type:** Bug

**Priority:** P2 (Affects multiple applications)

**Title:**
```
Android WebView: navigator.permissions.query() returns 'prompt' after PermissionRequest.grant()
```

**Description:** Use the template above, replacing:
- `[YOUR_USERNAME]` with your GitHub username
- `[Link to your GitHub repository]` with actual link
- Android version, device, WebView version

### Step 3: Attach Evidence
- [ ] Screenshot of Step 3 (shows 'prompt' bug)
- [ ] Screenshot of Step 4 (shows getUserMedia() works)
- [ ] Screen recording (if available)
- [ ] Link to GitHub repository

### Step 4: Submit and Track
- [ ] Submit the bug
- [ ] Note the bug ID (e.g., `chromium:1234567`)
- [ ] Add bug ID to your repository README
- [ ] Monitor for responses from Google engineers

## 📋 Optional: Also Report To

### Android Issue Tracker
If no response on Chromium:
- **URL:** https://issuetracker.google.com/issues?q=componentid:192705
- **Component:** Android > WebView
- Reference your Chromium bug report

### Stack Overflow (For Visibility)
Post a question linking to your bug report:
- **Title:** "Android WebView navigator.permissions.query() returns wrong state after grant"
- **Tags:** `android`, `webview`, `permissions-api`, `camera`
- Link to Chromium bug and GitHub repo

## 🎯 Example Bug Reports to Reference

Similar WebView bugs filed on Chromium:
- Search: https://bugs.chromium.org/p/chromium/issues/list?q=webview%20permissions
- Look for format and detail level

## 📞 Follow-Up Actions

After submitting:
- [ ] Share bug link with your development team
- [ ] Implement workaround in your production app
- [ ] Star the bug to get notifications
- [ ] Add yourself to CC list
- [ ] Respond promptly if engineers ask questions

## ⏰ Timeline Expectations

- **Acknowledgment:** 1-7 days (someone from Google will respond)
- **Investigation:** 2-8 weeks (engineers will investigate)
- **Fix:** 3-6 months (if accepted as a bug)
- **Release:** Next WebView stable release after fix

## 💡 Tips

1. **Be professional and factual** - No emotional language
2. **Be specific** - Include exact steps, versions, code
3. **Be helpful** - Provide reproduction repository
4. **Be patient** - Google gets many bug reports
5. **Be responsive** - Answer questions quickly

## ⚠️ Common Mistakes to Avoid

- ❌ Don't report as "Critical" unless it crashes apps
- ❌ Don't editorialize ("This is terrible", "Google broke...")
- ❌ Don't demand fixes or timelines
- ❌ Don't mark as duplicate if unsure
- ❌ Don't post the same bug multiple times

## ✅ What Makes a Good Bug Report

- ✅ Clear, reproducible steps
- ✅ Minimal reproduction case (your demo app is perfect)
- ✅ Expected vs actual behavior clearly stated
- ✅ Environment details provided
- ✅ Evidence attached (screenshots, videos)
- ✅ Professional tone
- ✅ Public repository for testing

---

## Quick Command Reference

### Get WebView Version via ADB
```bash
adb shell dumpsys webview
```

### Get Android Version
```bash
adb shell getprop ro.build.version.release
```

### Take Screenshot
```bash
adb shell screencap -p /sdcard/bug_screenshot.png
adb pull /sdcard/bug_screenshot.png
```

### Record Screen
```bash
adb shell screenrecord /sdcard/bug_demo.mp4
# (Run your test, Ctrl+C to stop)
adb pull /sdcard/bug_demo.mp4
```
