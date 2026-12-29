/*
 * Copyright (C) 2026 The LineageOS for PCs Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.desktop.display_capture_service.aidl;

import android.os.Bundle;

/**
 * Magic Pointer's callback (one-way, onResult is transaction 1 and onError transaction 2, as its client implements
 * them). onResult's Bundle holds the screen as a Bitmap under DisplayCaptureService.SCREENSHOT_KEY.
 */
oneway interface IDisplayCaptureCallback {
    void onResult(in Bundle result);

    void onError(int code, String message);
}
