package com.breik65.invoicesystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import com.breik65.invoicesystem.ui.navigation.NavGraph
import com.breik65.invoicesystem.ui.theme.InvoiceSystemTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            InvoiceSystemTheme {
                val navController = rememberNavController()
                NavGraph(navController)
            }
        }
    }
}
