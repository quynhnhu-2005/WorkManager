package com.example.blur_o_matic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.blur_o_matic.ui.theme.BlurOMatic2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val blurViewModel: BlurViewModel by viewModels { BlurViewModel.Factory }
        setContent {
            BlurOMatic2Theme {
                BluromaticScreen(blurViewModel = blurViewModel)
            }
        }
    }
}