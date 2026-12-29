# PcDisplayCapture

The display capture service of LineageOS for PCs for Google's Magic Pointer
(`com.google.android.desktop.gpointer.app`, "gPointer"), which comes with the `gemini` add-on
(device/pc/pc_x86_64, `addons/make_addon.py gemini`). Magic Pointer reads the screen under the pointer through a
service a Googlebook has in its system: this is our own implementation of it, with the names Magic Pointer looks for.

## Contract with Magic Pointer

| What | Value |
| --- | --- |
| Package | `com.google.android.desktop.display_capture_service`, `sharedUserId android.uid.system`, platform signature |
| Service | `com.google.android.desktop.display_capture_service.DisplayCaptureService`, exported |
| Permission to bind | `com.google.android.desktop.display_capture_service.BIND_SERVICE`, `signature\|privileged` (Magic Pointer is a priv-app) |
| Interface | `com.google.android.desktop.display_capture_service.aidl.IDisplayCaptureService`: transaction 1 `captureScreenShot(int displayId, IDisplayCaptureCallback callback)`, two-way |
| Callback | `...aidl.IDisplayCaptureCallback`, one-way: 1 `onResult(in Bundle)`, 2 `onError(int code, String message)` |
| Result | the Bundle holds a shared-memory `Bitmap` under `com.google.android.desktop.display_capture_service.SCREENSHOT` |
| Errors | 1: no picture came back; 2: capturing failed (the exception's message) |
| Switch | `Settings.Secure use_contextual_cursor` of the person: anything but 1 refuses the bind and every transaction (default 1) |

The names, the transaction numbers and the argument order come from the client side Magic Pointer speaks (its
`IDisplayCaptureService$Stub$Proxy` and `IDisplayCaptureCallback$Stub`). The code here is ours.

## How it works

- `DisplayCaptureService`: the binder; refuses everything while Magic Pointer is off for the person, and every
  caller but Magic Pointer.
- `CallerVerifier`: the caller's uid must hold `config_contextualCursorPackage` signed with
  `config_contextualCursorCertificate` (SHA-256 of Google's certificate for Magic Pointer, `res/values/config.xml`).
- `DisplayCapturer`: `IWindowManager.captureDisplay` with a synchronous listener, leaving the pointer and the status
  bar out of the picture (`CompositionFilterFlag.FLAG_MOUSE_CURSOR | FLAG_STATUS_BAR`); the window manager checks
  `READ_FRAME_BUFFER`, which the system user holds.

## Who gets it (HSUM)

The APK is in every system (`system_ext/app/PcDisplayCapture`, `device.mk`), installed for nobody:
`etc/pc-display-capture.xml` names it for the demo user type only, which these PCs never create. The gemini add-on's
`product/etc/sysconfig/pc-gemini.xml` adds the full users, so with the add-on the person (user 10 and any other full
user) has it, and its process runs as that user's system uid, capturing for that person's Magic Pointer. The
headless user 0 does not get it, as on a Googlebook. Android installs a system package for the users its allowlist
names when the system changes (the add-on changes the layers' fingerprint) and never uninstalls one on such a change:
after the add-on goes, the package stays installed and idle (nothing else may bind it).

## Checks

No Android build here. Static checks only (xmllint on the XML). It has not run on a device yet.
