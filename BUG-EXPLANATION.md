# How the Bug is Reproduced in webview-permissions-bug-test.html

## Overview

The HTML test page demonstrates the bug by using TWO JavaScript APIs that should be in sync but aren't:

1. **`navigator.permissions.query()`** - Checks permission state (BROKEN ❌)
2. **`navigator.mediaDevices.getUserMedia()`** - Actually uses the camera (WORKS ✅)

## 🔍 Key Functions

### 1. `checkPermissionState()` - Line 197-226

**What it does:** Queries the permission state using the Permissions API

```javascript
async function checkPermissionState() {
    // THIS IS WHERE THE BUG IS REVEALED
    const result = await navigator.permissions.query({ name: 'camera' });
    const state = result.state;  // Returns 'prompt', 'granted', or 'denied'
    
    log(`Camera permission state: ${state}`);
}
```

**Expected behavior:**
- Before granting: `state === 'prompt'` ✅
- After granting: `state === 'granted'` ✅

**Actual behavior in WebView:**
- Before granting: `state === 'prompt'` ✅
- After granting: `state === 'prompt'` ❌ **BUG!**

---

### 2. `requestCameraAccess()` - Line 230-275

**What it does:** Actually requests and uses the camera

```javascript
async function requestCameraAccess() {
    // THIS WORKS CORRECTLY - triggers Android permission dialog
    cameraStream = await navigator.mediaDevices.getUserMedia({
        video: true,
        audio: false
    });
    
    // If we get here, permission WAS granted
    log('✅ getUserMedia() SUCCESS - Camera access granted!');
}
```

**Behavior:**
- First call: Shows Android permission dialog
- User grants permission
- `getUserMedia()` succeeds - camera works ✅
- Second call: **NO dialog** (proves permission is remembered) ✅

---

## 🧪 The Test Flow (Reproducing the Bug)

### Automated Test Sequence (`runFullTest()` - Line 277-307)

```javascript
async function runFullTest() {
    // STEP 1: Check initial state
    await checkPermissionState();
    // Result: state = 'prompt' ✅ (correct - not decided yet)
    
    // STEP 2: Request camera (triggers Android permission dialog)
    await requestCameraAccess();
    // User grants permission → getUserMedia() succeeds ✅
    
    // STEP 3: Check state again 
    // ⚠️ THIS IS WHERE THE BUG SHOWS
    await checkPermissionState();
    // Expected: state = 'granted' ✅
    // Actual:   state = 'prompt' ❌ BUG!
    
    // STEP 4: Try getUserMedia again
    await requestCameraAccess();
    // Result: Works WITHOUT dialog ✅
    // This PROVES permission IS granted!
}
```

---

## 🐛 The Contradiction

At **Step 3** in the test, you see:

```javascript
// Check #1: Permissions API (WRONG)
navigator.permissions.query({ name: 'camera' })
// Returns: { state: 'prompt' } ❌
// Meaning: "Permission not decided yet"

// Check #2: Actually try to use camera (CORRECT)
navigator.mediaDevices.getUserMedia({ video: true })
// Result: Works immediately without dialog ✅
// Meaning: "Permission IS granted"
```

**The contradiction:**
- Permissions API says: "Permission not granted" ❌
- getUserMedia behavior proves: "Permission IS granted" ✅

---

## 📍 Exact Bug Location in HTML

### Line 201 - Where the Bug Manifests

```javascript
// THIS LINE RETURNS THE WRONG VALUE after Android grants permission
const result = await navigator.permissions.query({ name: 'camera' });
const state = result.state;  
// BUG: state === 'prompt' (should be 'granted')
```

### Line 235 - Proof the Permission IS Granted

```javascript
// THIS LINE WORKS - proves permission was granted
cameraStream = await navigator.mediaDevices.getUserMedia({
    video: true,
    audio: false
});
// No dialog appears on second call = permission is remembered ✅
```

---

## 🎯 Visual Flow in the Test Page

```
┌─────────────────────────────────────────────┐
│  Step 1: Check Permission State            │
│  navigator.permissions.query()             │
│  Result: state = 'prompt' ✅                │
└─────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────┐
│  Step 2: Request Camera Access             │
│  getUserMedia() → Android dialog shows     │
│  User clicks "Allow"                        │
│  Result: Camera works ✅                    │
└─────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────┐
│  Step 3: Check Permission State AGAIN      │
│  navigator.permissions.query()             │
│  Expected: state = 'granted' ✅             │
│  Actual:   state = 'prompt' ❌ BUG!         │
└─────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────┐
│  Step 4: Try getUserMedia AGAIN            │
│  getUserMedia() → NO dialog appears        │
│  Result: Camera works immediately ✅        │
│  (Proves permission IS granted)            │
└─────────────────────────────────────────────┘
```

---

## 🔬 Why This Proves It's a Bug

1. **Step 2 succeeds** → Android granted the permission via `PermissionRequest.grant()`
2. **Step 4 works without dialog** → WebView remembers the granted permission
3. **Step 3 returns 'prompt'** → Permissions API doesn't know about the grant

**Conclusion:** The WebView permission system (controlling `getUserMedia()`) and the Permissions API (controlling `query()`) are NOT synchronized.

---

## 💻 What Developers See

When a web app does this:

```javascript
// Check if we have permission
const permission = await navigator.permissions.query({ name: 'camera' });

if (permission.state === 'granted') {
    // Use camera
    startBarcodeScanner();
} else {
    // Show error: "Please grant camera permission"
    showPermissionError();
}
```

**In WebView with the bug:**
- Permission IS granted (via `request.grant()`)
- But `permission.state === 'prompt'` (not 'granted')
- App shows error even though permission is granted
- User is confused: "I already granted permission!" 😕

---

## 📝 Test Page UI

The HTML page shows:

### Before Permission Grant:
```
Permission State: prompt ⚠️
Permission state is PROMPT (not decided)
```

### After Permission Grant (BUG):
```
Permission State: prompt ⚠️  ← SHOULD BE 'granted'
Permission state is PROMPT (not decided)  ← WRONG!

But getUserMedia() works without dialog ← CONTRADICTION
```

### Expected (Correct Behavior):
```
Permission State: granted ✅
Permission is GRANTED
```

---

## 🎪 Summary

**The bug is reproduced at:**
- **Line 201:** `navigator.permissions.query({ name: 'camera' })`
- **Step 3** of the automated test
- After Android calls `PermissionRequest.grant()`

**The bug manifests as:**
- `result.state` returns `'prompt'` instead of `'granted'`
- Even though `getUserMedia()` works (proving permission IS granted)

**This breaks:**
- Any web app checking permission state before using camera
- SAP BarcodeScanner, QR code readers, video chat apps, etc.
