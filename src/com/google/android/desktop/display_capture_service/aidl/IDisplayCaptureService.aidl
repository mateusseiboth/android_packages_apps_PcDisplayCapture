/*
 * Copyright (C) 2026 The LineageOS for PCs Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.desktop.display_capture_service.aidl;

import com.google.android.desktop.display_capture_service.aidl.IDisplayCaptureCallback;

/**
 * The interface Magic Pointer (com.google.android.desktop.gpointer.app) binds to read the screen under the pointer.
 * Descriptor, method order and arguments are the ones its client speaks (transaction 1, a two-way call): this file
 * is written from that contract, so it has to keep them.
 */
interface IDisplayCaptureService {
    /** Captures displayId and answers on callback: onResult with the picture, or onError. */
    void captureScreenShot(int displayId, IDisplayCaptureCallback callback);
}
