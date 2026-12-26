package example.library.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import example.library.LibraryApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // adb shell am start -n example.library/.android.MainActivity --ez before true
        val before = intent.getBooleanExtra("before", false)
        val greek = intent.getBooleanExtra("greek", false)
        setContent { LibraryApp(before = before, greek = greek, onBack = ::finish) }
    }
}
