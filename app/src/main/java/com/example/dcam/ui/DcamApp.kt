package com.example.dcam.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.dcam.ui.capture.CaptureScreen
import com.example.dcam.ui.library.LibraryScreen
import com.example.dcam.ui.theme.Amber
import com.example.dcam.ui.theme.Bone
import com.example.dcam.ui.theme.Charcoal
import com.example.dcam.ui.theme.Ink
import com.example.dcam.ui.theme.Mist

/** Two screens: the camera, and the library it opens from the shutter row. Looks live on the camera. */
enum class AppTab { CAPTURE, LIBRARY }

private fun granted(context: android.content.Context, permission: String) =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

/** Root: three destinations (Capture is the landing screen) and the permission gate. */
@Composable
fun DcamApp(vm: AppViewModel) {
    val context = LocalContext.current
    var tab by rememberSaveable { mutableStateOf(AppTab.CAPTURE) }
    var cameraOk by remember { mutableStateOf(granted(context, Manifest.permission.CAMERA)) }

    val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        cameraOk = result[Manifest.permission.CAMERA] == true || granted(context, Manifest.permission.CAMERA)
    }
    LaunchedEffect(Unit) {
        if (!cameraOk) {
            permissions.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
        }
    }

    if (tab == AppTab.LIBRARY) BackHandler { tab = AppTab.CAPTURE }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        when (tab) {
            AppTab.CAPTURE -> if (cameraOk) {
                CaptureScreen(vm, onOpenLibrary = { tab = AppTab.LIBRARY })
            } else {
                PermissionPane(onGrant = {
                    permissions.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
                })
            }
            AppTab.LIBRARY -> LibraryScreen(vm, onBack = { tab = AppTab.CAPTURE })
        }
    }
}

@Composable
private fun PermissionPane(onGrant: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("DCAM needs camera access", color = Bone, fontSize = 18.sp)
        Text(
            "Camera permission is required to show the preview and capture photos. Microphone is optional and is only used for video audio.",
            color = Mist, fontSize = 13.sp, textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp),
        )
        Button(onClick = onGrant, colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Ink)) {
            Text("Grant access")
        }
    }
}
