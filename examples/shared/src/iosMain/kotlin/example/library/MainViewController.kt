package example.library

import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** Called from `iosApp/LibraryExample.swift`. */
fun mainViewController(page: String?, greek: Boolean): UIViewController {
    // ActionScreen already makes room for the keyboard. By default Compose also moves the whole
    // view, and the field's label then ends up behind the clock.
    return ComposeUIViewController(configure = { onFocusBehavior = OnFocusBehavior.DoNothing }) {
        LibraryApp(ExamplePage.named(page), greek, onBack = {})
    }
}
