package com.example.dcam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dcam.ui.AppViewModel
import com.example.dcam.ui.DcamApp
import com.example.dcam.ui.theme.DCAMTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DCAMTheme {
                val vm: AppViewModel = viewModel()
                DcamApp(vm)
            }
        }
    }
}
