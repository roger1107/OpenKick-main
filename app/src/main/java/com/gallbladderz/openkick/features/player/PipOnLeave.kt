/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.gallbladderz.openkick.features.player

import android.app.PictureInPictureParams
import android.os.Build
import android.util.Rational
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.gallbladderz.openkick.core.ui.utils.findActivity

/** MainActivity avisa aquí desde onUserLeaveHint. */
internal object UserLeaveHint {
    var listener: Runnable? = null
}

/** Android 8 a 11 no tienen setAutoEnterEnabled: se entra a la ventana flotante al salir. */
@Composable
internal fun PipOnLeave(enabled: Boolean, clearActions: Boolean = false) {
    val context = LocalContext.current
    val currentEnabled by rememberUpdatedState(enabled)

    DisposableEffect(context) {
        val activity = context.findActivity()
        val listener = Runnable {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                Build.VERSION.SDK_INT < Build.VERSION_CODES.S &&
                currentEnabled
            ) {
                val params = PictureInPictureParams.Builder().setAspectRatio(Rational(16, 9))
                if (clearActions) params.setActions(emptyList())
                runCatching { activity?.enterPictureInPictureMode(params.build()) }
            }
        }
        UserLeaveHint.listener = listener
        onDispose {
            if (UserLeaveHint.listener === listener) UserLeaveHint.listener = null
        }
    }
}
