package com.example.dcam.ui.library

import android.content.Intent
import android.graphics.Bitmap
import android.provider.MediaStore
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dcam.media.LibraryItem
import com.example.dcam.ui.AppViewModel
import com.example.dcam.ui.common.Pill
import com.example.dcam.ui.theme.Amber
import com.example.dcam.ui.theme.Bone
import com.example.dcam.ui.theme.Charcoal
import com.example.dcam.ui.theme.Ink
import com.example.dcam.ui.theme.Mist
import com.example.dcam.ui.theme.Steel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class Filter(val label: String) { ALL("All"), PHOTOS("Photos"), VIDEOS("Videos"), GRADED("Graded"), ORIGINALS("Originals") }

@Composable
fun LibraryScreen(vm: AppViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var items by remember { mutableStateOf<List<LibraryItem>>(emptyList()) }
    var filter by remember { mutableStateOf(Filter.ALL) }
    var selected by remember { mutableStateOf<LibraryItem?>(null) }

    LaunchedEffect(vm.libraryVersion) {
        items = vm.loadLibrary()
    }

    // Android 11+ requires the user to confirm deletes of media we did not just create.
    val deleteLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            selected = null
            vm.refreshLibrary()
        }
    }

    val shown = items.filter {
        when (filter) {
            Filter.ALL -> true
            Filter.PHOTOS -> !it.isVideo
            Filter.VIDEOS -> it.isVideo
            Filter.GRADED -> !it.isVideo && it.name.contains("_graded")
            Filter.ORIGINALS -> !it.isVideo && it.folder.contains("Originals")
        }
    }

    Column(Modifier.fillMaxSize().background(Ink).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            Text("Library", color = Bone, fontSize = 22.sp, fontWeight = FontWeight.Light, modifier = Modifier.weight(1f))
            Pill("BACK TO CAMERA") { onBack() }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(Filter.values().toList()) { f -> Pill(f.label, selected = filter == f) { filter = f } }
        }
        if (shown.isEmpty()) {
            Text(
                "Nothing here yet. Photos and videos you capture appear in Pictures/DCAM and Movies/DCAM.",
                color = Mist, fontSize = 13.sp, modifier = Modifier.padding(16.dp),
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(shown) { item ->
                Thumb(item, selected = selected?.uri == item.uri) { selected = item }
            }
        }

        selected?.let { item ->
            Column(Modifier.fillMaxWidth().background(Charcoal).padding(12.dp)) {
                Text(item.name, color = Bone, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(item.folder, color = Mist, fontSize = 12.sp)
                Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("OPEN") { openItem(context, item) }
                    Pill("SHARE") { shareItem(context, item) }
                    Pill("DELETE") {
                        val pi = MediaStore.createDeleteRequest(context.contentResolver, listOf(item.uri))
                        deleteLauncher.launch(IntentSenderRequest.Builder(pi.intentSender).build())
                    }
                    Pill("CLOSE") { selected = null }
                }
            }
        }
    }
}

@Composable
private fun Thumb(item: LibraryItem, selected: Boolean, onClick: () -> Unit) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, item.uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.loadThumbnail(item.uri, Size(300, 300), null).asImageBitmap()
            }.getOrNull()
        }
    }
    Box(
        Modifier
            .aspectRatio(1f)
            .background(Steel)
            .border(if (selected) 2.dp else 0.dp, if (selected) Amber else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.BottomStart,
    ) {
        bitmap?.let {
            Image(bitmap = it, contentDescription = item.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        if (item.isVideo) {
            Text("VIDEO", color = Bone, fontSize = 9.sp, modifier = Modifier.padding(4.dp).background(Ink.copy(alpha = 0.6f)).padding(horizontal = 4.dp))
        }
    }
}

private fun openItem(context: android.content.Context, item: LibraryItem) {
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(item.uri, if (item.isVideo) "video/*" else "image/*")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(intent, "Open with"))
}

private fun shareItem(context: android.content.Context, item: LibraryItem) {
    val intent = Intent(Intent.ACTION_SEND)
        .setType(if (item.isVideo) "video/*" else "image/*")
        .putExtra(Intent.EXTRA_STREAM, item.uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(intent, "Share"))
}
