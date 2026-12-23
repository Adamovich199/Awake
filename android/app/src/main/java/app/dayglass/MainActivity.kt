package app.dayglass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import app.dayglass.ui.DayglassAppRoot
import app.dayglass.ui.MainViewModel
import app.dayglass.ui.theme.DayglassTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialTab = intent?.getStringExtra("open_tab")
        setContent {
            DayglassTheme {
                val app = application as DayglassApplication
                val viewModel: MainViewModel = viewModel(
                    factory = MainViewModel.Factory(app)
                )
                DayglassAppRoot(
                    viewModel = viewModel,
                    initialTabRoute = initialTab
                )
            }
        }
    }
}
