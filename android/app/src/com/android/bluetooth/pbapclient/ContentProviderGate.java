/*
 * Copyright (c) Qualcomm Technologies, Inc. and/or its subsidiaries.
 * SPDX-License-Identifier: BSD-3-Clause-Clear.
 */
package com.android.bluetooth.pbapclient;

import android.content.ContentProviderClient;
import android.content.Context;
import android.os.SystemClock;
import android.os.UserManager;
import android.util.Log;

final class ContentProviderGate {

    private ContentProviderGate() {}

    static boolean awaitProviderAvailable(
            Context context,
            String authority,
            int pollCount,
            long pollIntervalMs,
            String logTag) {
        int remaining = pollCount;
        while (remaining > 0) {
            if (providerResponds(context, authority)) {
                return true;
            }
            remaining--;
            if (remaining > 0) {
                Log.w(
                        logTag,
                        buildRetryMessage(
                                authority, pollCount - remaining, pollCount, pollIntervalMs));
                SystemClock.sleep(pollIntervalMs);
            }
        }
        Log.e(logTag, buildTimeoutMessage(authority, pollCount));
        return false;
    }

    private static boolean providerResponds(Context context, String authority) {
        UserManager userManager = context.getSystemService(UserManager.class);
        if (userManager != null && !userManager.isUserUnlocked()) {
            return false;
        }
        ContentProviderClient client =
                context.getContentResolver()
                        .acquireContentProviderClient(authority);
        if (client == null) {
            return false;
        }
        client.release();
        return true;
    }

    private static String buildRetryMessage(
            String authority, int pollsDone, int pollCount, long pollIntervalMs) {
        return "Content provider for '"
                + authority
                + "' not yet reachable; poll "
                + pollsDone
                + " of "
                + pollCount
                + " failed, waiting "
                + pollIntervalMs
                + "ms before next poll.";
    }

    private static String buildTimeoutMessage(String authority, int pollCount) {
        return "Content provider for '"
                + authority
                + "' remained unreachable after "
                + pollCount
                + " polls; abandoning.";
    }
}
