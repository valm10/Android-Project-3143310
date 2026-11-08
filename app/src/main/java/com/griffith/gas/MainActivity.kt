package com.griffith.gas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.griffith.gas.ui.screen.AppNavigation
import com.griffith.gas.ui.theme.GasTheme

//App Main Activity
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GasTheme {
                //Navigation scheme for the app with a theme
                AppNavigation()
            }
        }
    }
}
