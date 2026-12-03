package com.visionpath.ai.ar_navigation

import android.content.Context
import com.google.ar.core.ArCoreApk

/** Checks whether this phone supports Google ARCore (do this on your own phone model first). */
object ArSupport {
    fun describe(context: Context): String =
        when (ArCoreApk.getInstance().checkAvailability(context)) {
            ArCoreApk.Availability.SUPPORTED_INSTALLED -> "ARCore: supported and installed."
            ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD,
            ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED -> "ARCore: supported, needs install or update from Google Play."
            ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE -> "ARCore: not supported on this phone. The arrow overlay still works."
            else -> "ARCore: status unknown. The arrow overlay still works."
        }
}
