package com.example.dcam.ui.capture

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dcam.data.Preset
import com.example.dcam.ui.AppViewModel
import com.example.dcam.ui.common.Pill
import com.example.dcam.ui.common.SectionLabel
import com.example.dcam.ui.theme.Bone
import com.example.dcam.ui.theme.Mist

/** LUT tools, shown inside the Colour sheet: import a .cube file, or pick one that is already loaded. */
@Composable
fun LutSection(vm: AppViewModel) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let { vm.importLut(it) }
    }
    Column(Modifier.fillMaxWidth()) {
        Pill("IMPORT .CUBE") { picker.launch(arrayOf("*/*")) }
        if (vm.lutNames.isEmpty()) {
            Text(
                "Import a 3D .cube file from your phone's storage. It is copied into the app and used on the preview, video and photos.",
                color = Mist, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp),
            )
        }
        LazyRow(
            Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(vm.lutNames) { n ->
                Pill(n.removeSuffix(".cube"), selected = vm.lutName == n) { vm.selectLut(n) }
            }
        }
    }
}

/** Saved presets: the look, colour and film settings, the guide and frame rate, under one name. */
@Composable
fun PresetSection(vm: AppViewModel) {
    var name by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth()) {
        Text("Saves the look, colour and film settings, the guide and frame rate.", color = Mist, fontSize = 12.sp)
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                placeholder = { Text("Preset name", color = Mist) },
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Pill("SAVE") {
                vm.savePreset(name)
                name = ""
            }
        }
        vm.presets.forEach { p: Preset ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(p.name, color = Bone, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Pill("APPLY") { vm.applyPreset(p) }
                Spacer(Modifier.width(6.dp))
                Pill("DELETE") { vm.deletePreset(p.name) }
            }
        }
    }
}
