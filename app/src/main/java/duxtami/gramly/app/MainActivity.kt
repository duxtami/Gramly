package duxtami.gramly.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import duxtami.gramly.app.ui.ScaleApp
import duxtami.gramly.app.ui.ScaleViewModel
import duxtami.gramly.app.ui.theme.ScaleTheme
import duxtami.gramly.app.ui.theme.isDarkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: ScaleViewModel = viewModel()
            val dark = isDarkTheme(vm.themeMode)
            LaunchedEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                )
            }
            ScaleTheme(
                themeMode = vm.themeMode,
                dynamicColor = vm.dynamicColor,
                amoled = vm.amoled,
            ) {
                ScaleApp(vm = vm)
            }
        }
    }
}
