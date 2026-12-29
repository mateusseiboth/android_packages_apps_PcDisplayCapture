/*
 * Copyright (C) 2026 The LineageOS for PCs Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.desktop.display_capture_service;

import android.app.Service;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import android.provider.Settings;
import android.util.Log;

import com.google.android.desktop.display_capture_service.aidl.IDisplayCaptureCallback;
import com.google.android.desktop.display_capture_service.aidl.IDisplayCaptureService;

/**
 * The screen picture Magic Pointer asks for, as the Googlebook's display capture service gives it: the same package,
 * component, permission and interface, so Google's Magic Pointer binds to it unchanged. It runs as the system user of
 * the person who called it (installed for full users only, pc-gemini.xml of the gemini add-on), so each person's
 * Magic Pointer reads its own screen.
 */
public final class DisplayCaptureService extends Service {
    private static final String TAG = "DisplayCaptureService";

    /** The Bundle key of the picture, the one Magic Pointer reads. */
    static final String SCREENSHOT_KEY = "com.google.android.desktop.display_capture_service.SCREENSHOT";

    /** Magic Pointer's own switch for the person (Settings.Secure); on unless set to 0, as on a Googlebook. */
    private static final String USE_CONTEXTUAL_CURSOR = "use_contextual_cursor";

    /** onError codes of the Googlebook's service: no picture came back, or capturing failed. */
    static final int ERROR_NO_PICTURE = 1;
    static final int ERROR_FAILED = 2;

    private final DisplayCapturer mCapturer = new DisplayCapturer();
    private CallerVerifier mCallerVerifier;

    private final IDisplayCaptureService.Stub mBinder = new IDisplayCaptureService.Stub() {
        @Override
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (!isEnabled()) {
                Log.d(TAG, "Magic Pointer is off for this person, transaction refused");
                return false;
            }
            mCallerVerifier.requireCaller(Binder.getCallingUid());
            return super.onTransact(code, data, reply, flags);
        }

        @Override
        public void captureScreenShot(int displayId, IDisplayCaptureCallback callback) throws RemoteException {
            sendCapture(displayId, callback);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        mCallerVerifier = CallerVerifier.create(this);
    }

    @Override
    public IBinder onBind(Intent intent) {
        if (!isEnabled()) {
            Log.d(TAG, "Magic Pointer is off for this person, no binder");
            return null;
        }
        return mBinder;
    }

    private boolean isEnabled() {
        return Settings.Secure.getInt(getContentResolver(), USE_CONTEXTUAL_CURSOR, 1) == 1;
    }

    private void sendCapture(int displayId, IDisplayCaptureCallback callback) throws RemoteException {
        final Bundle result;
        try {
            result = buildResult(mCapturer.capture(displayId));
        } catch (RemoteException | RuntimeException e) {
            Log.e(TAG, "Capturing display " + displayId + " failed", e);
            callback.onError(ERROR_FAILED, String.valueOf(e.getMessage()));
            return;
        }
        if (result == null) {
            callback.onError(ERROR_NO_PICTURE, "Failed to capture screenshot");
            return;
        }
        callback.onResult(result);
    }

    /** The picture in shared memory, so it crosses to Magic Pointer's process in one piece; null without one. */
    private static Bundle buildResult(Bitmap picture) {
        if (picture == null) {
            return null;
        }
        Bundle result = new Bundle();
        result.putParcelable(SCREENSHOT_KEY, picture.asShared());
        return result;
    }
}
