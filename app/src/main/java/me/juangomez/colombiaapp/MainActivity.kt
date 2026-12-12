package me.juangomez.colombiaapp

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import me.juangomez.colombiaapp.data.repository.AuthRepository
import me.juangomez.colombiaapp.ui.navigation.AppNavHost
import me.juangomez.colombiaapp.ui.navigation.AppRoute
import me.juangomez.colombiaapp.ui.theme.ColombiaAppTheme
import me.juangomez.colombiaapp.ui.theme.CreamBackground
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                CreamBackground.toArgb(),
                CreamBackground.toArgb()
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.WHITE,
                Color.WHITE
            )
        )
        val startDestination = if (authRepository.getCurrentUser() != null) {
            AppRoute.MyPlaces
        } else {
            AppRoute.Login
        }
        setContent {
            ColombiaAppTheme {
                ParcheColombiaApp(startDestination = startDestination)
            }
        }
    }
}

@Composable
fun ParcheColombiaApp(startDestination: AppRoute) {
    val navController = rememberNavController()
    AppNavHost(
        navController = navController,
        startDestination = startDestination
    )
}
