package com.melo.music

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

private data class Track(val uri: Uri, val title: String)

class MainActivity : ComponentActivity() {
    private lateinit var player: ExoPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()

        setContent {
            MeloApp(
                player = player,
                onPickFiles = { uris ->
                    uris.forEach { uri ->
                        try {
                            contentResolver.takePersistableUriPermission(
                                uri,
                                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        } catch (_: Exception) { }
                    }
                }
            )
        }
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}

@Composable
private fun MeloApp(player: ExoPlayer, onPickFiles: (List<Uri>) -> Unit) {
    val tracks = remember { mutableStateListOf<Track>() }
    var selectedTab by remember { mutableStateOf(0) }
    var currentTitle by remember { mutableStateOf("Nothing playing") }
    var isPlaying by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onPickFiles(uris)
            uris.forEach { uri ->
                val name = uri.lastPathSegment
                    ?.substringAfterLast('/')
                    ?.substringAfterLast(':')
                    ?.substringBeforeLast('.')
                    ?.ifBlank { "Unknown track" } ?: "Unknown track"
                if (tracks.none { it.uri == uri }) tracks.add(Track(uri, name))
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFB69CFF),
            background = Color(0xFF101116),
            surface = Color(0xFF1B1D26)
        )
    ) {
        Scaffold(
            containerColor = Color(0xFF101116),
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF191B23)) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Home, null) },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.LibraryMusic, null) },
                        label = { Text("Library") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.Add, null) },
                        label = { Text("Add music") }
                    )
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Text("melo.", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(18.dp))
                when (selectedTab) {
                    0 -> {
                        Text("Your music, your world", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                        Text("Your collection, ready offline.", color = Color.LightGray, modifier = Modifier.padding(top = 5.dp))
                        Spacer(Modifier.height(22.dp))
                        Text("Recently added", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        TrackList(tracks, onPlay = { index ->
                            playTrack(player, tracks, index)
                            currentTitle = tracks[index].title
                            isPlaying = true
                        })
                    }
                    1 -> {
                        Text("Your Library", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(12.dp))
                        Text("Songs  •  ${tracks.size}", color = Color.LightGray)
                        Spacer(Modifier.height(12.dp))
                        TrackList(tracks, onPlay = { index ->
                            playTrack(player, tracks, index)
                            currentTitle = tracks[index].title
                            isPlaying = true
                        })
                    }
                    else -> {
                        Text("Add music", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                        Text("Import audio files stored on your device.", color = Color.LightGray, modifier = Modifier.padding(top = 8.dp))
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = { picker.launch(arrayOf("audio/*")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Add, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Choose audio files")
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Tip: You can select multiple audio files at once.", color = Color.Gray, fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                if (tracks.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(Color(0xFF242632), RoundedCornerShape(16.dp))
                            .clickable {
                                if (player.isPlaying) {
                                    player.pause()
                                    isPlaying = false
                                } else {
                                    player.play()
                                    isPlaying = true
                                }
                            }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(currentTitle, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Local music", color = Color.LightGray, fontSize = 12.sp)
                        }
                        IconButton(onClick = {
                            if (player.isPlaying) { player.pause(); isPlaying = false }
                            else { player.play(); isPlaying = true }
                        }) {
                            Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackList(tracks: List<Track>, onPlay: (Int) -> Unit) {
    if (tracks.isEmpty()) {
        Box(Modifier.fillMaxWidth().padding(vertical = 35.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Your music journey starts here", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("Import audio files to build your library.", color = Color.Gray, fontSize = 13.sp)
            }
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(tracks) { index, track ->
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .background(Color(0xFF1B1D26), RoundedCornerShape(14.dp))
                        .clickable { onPlay(index) }
                        .padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(44.dp).background(Color(0xFF343044), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.LibraryMusic, null, tint = Color(0xFFB69CFF))
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(track.title, color = Color.White, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Icon(Icons.Default.PlayArrow, null, tint = Color.White)
                }
            }
        }
    }
}

private fun playTrack(player: ExoPlayer, tracks: List<Track>, index: Int) {
    player.setMediaItems(tracks.map { MediaItem.fromUri(it.uri) }, index, 0L)
    player.prepare()
    player.play()
}
