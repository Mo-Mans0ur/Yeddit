package com.example.yeddit.ui

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController

// Goes back one screen. Taps during the transition are ignored, so a quick double tap
// on a back button never removes the first screen and leaves an empty page.
fun NavController.goBackOnce() {
    val settled = currentBackStackEntry?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) == true
    if (settled && previousBackStackEntry != null) popBackStack()
}
