package example.library

import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** Called from `iosApp/LibraryExample.swift`. */
fun mainViewController(before: Boolean, form: Boolean, greek: Boolean): UIViewController {
    val page = when {
        form -> ExamplePage.Card
        before -> ExamplePage.BookBefore
        else -> ExamplePage.Book
    }
    // ActionScreen already makes room for the keyboard. By default Compose also moves the whole
    // view, and the field's label then ends up behind the clock.
    return ComposeUIViewController(configure = { onFocusBehavior = OnFocusBehavior.DoNothing }) {
        LibraryApp(page, greek, onBack = {})
    }
}
