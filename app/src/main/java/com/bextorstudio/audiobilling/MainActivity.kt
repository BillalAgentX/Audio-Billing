package com.bextorstudio.audiobilling

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bextorstudio.audiobilling.ui.billing.BillingRoot
import com.bextorstudio.audiobilling.ui.theme.JetPackTestingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JetPackTestingTheme {
                BillingRoot()
            }
        }
    }
}
