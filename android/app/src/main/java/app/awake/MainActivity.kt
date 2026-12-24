package app.awake

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import app.awake.ui.AwakeAppRoot
import app.awake.ui.MainViewModel
import app.awake.ui.theme.AwakeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialTab = intent?.getStringExtra("open_tab")
        setContent {
            AwakeTheme {
                val app = application as AwakeApplication
                val viewModel: MainViewModel = viewModel(
                    factory = MainViewModel.Factory(app)
                )
                AwakeAppRoot(
                    viewModel = viewModel,
                    initialTabRoute = initialTab
                )
            }
        }
    }
}
