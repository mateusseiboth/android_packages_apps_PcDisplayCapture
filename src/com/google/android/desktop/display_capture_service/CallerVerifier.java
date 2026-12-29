/*
 * Copyright (C) 2026 The LineageOS for PCs Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.desktop.display_capture_service;

import android.content.Context;
import android.content.pm.PackageManager;

import com.android.internal.util.HexDump;

import java.util.Arrays;

/**
 * Only Magic Pointer gets the screen: the caller's uid must hold its package, signed with its certificate
 * (res/values/config.xml). The bind permission already limits callers to privileged apps; this narrows it to the one
 * app that needs the picture, as the Googlebook's service does.
 */
final class CallerVerifier {
    private final PackageManager mPackageManager;
    private final String mPackage;
    private final byte[] mCertificate;

    private CallerVerifier(PackageManager packageManager, String packageName, byte[] certificate) {
        mPackageManager = packageManager;
        mPackage = packageName;
        mCertificate = certificate;
    }

    static CallerVerifier create(Context context) {
        return new CallerVerifier(context.getPackageManager(),
                context.getString(R.string.config_contextualCursorPackage),
                HexDump.hexStringToByteArray(context.getString(R.string.config_contextualCursorCertificate)));
    }

    /** Throws SecurityException, which goes back to the caller, unless uid is Magic Pointer's. */
    void requireCaller(int uid) {
        String[] packages = mPackageManager.getPackagesForUid(uid);
        if (!isMagicPointer(packages)) {
            throw new SecurityException("Caller not allowed: " + Arrays.toString(packages));
        }
    }

    private boolean isMagicPointer(String[] packages) {
        return packages != null && Arrays.asList(packages).contains(mPackage)
                && mPackageManager.hasSigningCertificate(mPackage, mCertificate, PackageManager.CERT_INPUT_SHA256);
    }
}
