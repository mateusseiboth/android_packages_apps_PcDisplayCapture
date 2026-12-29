/*
 * Copyright (C) 2026 The LineageOS for PCs Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.desktop.display_capture_service;

import android.graphics.Bitmap;
import android.gui.CompositionFilterFlag;
import android.os.RemoteException;
import android.view.WindowManagerGlobal;
import android.window.ScreenCaptureInternal;

/** One picture of a display through the window manager (READ_FRAME_BUFFER, which the system user holds). */
final class DisplayCapturer {
    /** Magic Pointer reads what is under the pointer: the pointer itself and the status bar stay out of the picture. */
    private static final int EXCLUDED_LAYERS =
            CompositionFilterFlag.FLAG_MOUSE_CURSOR | CompositionFilterFlag.FLAG_STATUS_BAR;

    /** The display's picture, or null when the window manager gave none (it waits a few seconds at most). */
    Bitmap capture(int displayId) throws RemoteException {
        ScreenCaptureInternal.CaptureArgs args = new ScreenCaptureInternal.CaptureArgs.Builder<>()
                .setExclusionMask(EXCLUDED_LAYERS)
                .build();
        ScreenCaptureInternal.SynchronousScreenCaptureListener listener =
                ScreenCaptureInternal.createSyncCaptureListener();
        WindowManagerGlobal.getWindowManagerService().captureDisplay(displayId, args, listener);
        ScreenCaptureInternal.ScreenshotHardwareBuffer buffer = listener.getBuffer();
        return buffer == null ? null : buffer.asBitmap();
    }
}
