package example.library.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import example.library.ExamplePage
import example.library.LibraryApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // adb shell am start -n example.library/.android.MainActivity --ez form true
        val page = when {
            intent.getBooleanExtra("form", false) -> ExamplePage.Card
            intent.getBooleanExtra("before", false) -> ExamplePage.BookBefore
            else -> ExamplePage.Book
        }
        val greek = intent.getBooleanExtra("greek", false)
        setContent { LibraryApp(page, greek, onBack = ::finish) }
    }
}
