package com.vinay.skynow

import android.graphics.Color
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/**
 * Draws the app behind the status / navigation bars (required when targeting
 * recent SDKs). Every SkyNow screen starts with a gradient, so status-bar icons
 * are always light.
 *
 * @param darkNavigationBar true when the bottom of the screen is also a gradient
 *        (login, detail). false when it is a normal surface (bottom navigation),
 *        so the system picks light/dark icons from the current theme.
 */
fun ComponentActivity.setupEdgeToEdge(darkNavigationBar: Boolean) {
    enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        navigationBarStyle = if (darkNavigationBar) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        }
    )
}

/**
 * Adds the system-bar insets on top of the view's existing padding so content
 * never hides behind the status bar, gesture bar or (optionally) the keyboard.
 */
fun View.applySystemBarInsets(
    top: Boolean = false,
    bottom: Boolean = false,
    includeIme: Boolean = false
) {
    val startLeft = paddingLeft
    val startTop = paddingTop
    val startRight = paddingRight
    val startBottom = paddingBottom

    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        val bottomInset = if (includeIme) {
            maxOf(bars.bottom, insets.getInsets(WindowInsetsCompat.Type.ime()).bottom)
        } else {
            bars.bottom
        }
        v.updatePadding(
            left = startLeft + bars.left,
            top = startTop + if (top) bars.top else 0,
            right = startRight + bars.right,
            bottom = startBottom + if (bottom) bottomInset else 0
        )
        insets
    }
    ViewCompat.requestApplyInsets(this)
}
