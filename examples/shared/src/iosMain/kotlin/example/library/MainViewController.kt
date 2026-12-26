package example.library

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** Called from `iosApp/LibraryExample.swift`. */
fun mainViewController(before: Boolean, greek: Boolean): UIViewController =
    ComposeUIViewController { LibraryApp(before = before, greek = greek, onBack = {}) }
