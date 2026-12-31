package echo.music.iad1tya.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import echo.music.iad1tya.LocalPlayerConnection
import echo.music.iad1tya.extensions.toMediaItem
import echo.music.iad1tya.playback.queues.ListQueue
import echo.music.iad1tya.viewmodels.JayHubViewModel
import java.time.format.DateTimeFormatter

@Composable
fun JayHubScreen(navController: NavController, viewModel: JayHubViewModel = hiltViewModel()) {
  val downloaded by viewModel.downloaded.collectAsStateWithLifecycle()
  val topSongs by viewModel.topSongs.collectAsStateWithLifecycle()
  val topArtists by viewModel.topArtists.collectAsStateWithLifecycle()
  val firstEvent by viewModel.firstEvent.collectAsStateWithLifecycle()
  val player = LocalPlayerConnection.current
  val context = LocalContext.current
  var query by remember { mutableStateOf("") }
  var lockedArtist by remember { mutableStateOf<String?>(null) }
  var mood by remember { mutableStateOf("All") }
  var dataBudgetMb by remember { mutableStateOf("500") }
  val artists = remember(downloaded) {
    downloaded.flatMap { it.artists }.map { it.name }.distinct().sorted()
  }
  val filtered = remember(downloaded, query, lockedArtist, mood) {
    downloaded.filter { song ->
      (lockedArtist == null || song.artists.any { it.name == lockedArtist }) &&
      (query.isBlank() || song.title.contains(query, true) || song.artists.any { it.name.contains(query, true) }) &&
      (mood == "All" || song.title.contains(mood, true))
    }
  }
  fun play(list: List<echo.music.iad1tya.db.entities.Song>, shuffle: Boolean = false) {
    if (list.isEmpty()) return
    val queue = if (shuffle) list.shuffled() else list
    player?.playQueue(ListQueue(title = lockedArtist ?: "Jay Music", items = queue.map { it.toMediaItem() }))
  }
  LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    item { Text("Jay Hub", style = MaterialTheme.typography.headlineMedium) }
    item {
      Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
        Text("Top artist", style = MaterialTheme.typography.labelLarge)
        Text(topArtists.firstOrNull()?.artist?.name ?: "Keep listening", style = MaterialTheme.typography.titleLarge)
        val top = topSongs.firstOrNull()
        Text("Top song: ${top?.title ?: "—"}")
        if (top != null) Text("You've listened to this song ${top.songCountListened ?: 0} times since ${firstEvent?.event?.timestamp?.format(DateTimeFormatter.ofPattern("d MMM yyyy")) ?: "you started"}")
      } }
    }
    item { Text("Artist lock — downloaded only", style = MaterialTheme.typography.titleMedium) }
    item { OutlinedTextField(query, { query = it }, label = { Text("Search artist or song") }, modifier = Modifier.fillMaxWidth()) }
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(lockedArtist == null, { lockedArtist = null }, label = { Text("All") })
        artists.filter { query.isBlank() || it.contains(query, true) }.take(3).forEach { artist ->
          FilterChip(lockedArtist == artist, { lockedArtist = artist }, label = { Text(artist) })
        }
      }
    }
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { play(filtered) }) { Text("Play ${filtered.size}") }
        Button(onClick = { play(filtered, true) }) { Text("Shuffle") }
        OutlinedButton(onClick = { play(downloaded.shuffled().take(30)) }) { Text("Offline radio") }
      }
    }
    item { Text("Mood queue", style = MaterialTheme.typography.titleMedium) }
    item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf("All", "Love", "Night", "Haven", "Stone").forEach { m ->
        FilterChip(mood == m, { mood = m }, label = { Text(m) })
      } } }
    item {
      Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
        Text("Data budget", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(dataBudgetMb, { dataBudgetMb = it.filter(Char::isDigit) }, label = { Text("Monthly MB budget") })
        Text("Downloaded songs use 0 MB. At ~3 MB/song, budget ≈ ${(dataBudgetMb.toIntOrNull() ?: 0) / 3} streamed songs.")
        Spacer(Modifier.height(8.dp))
        Text("Lyric meaning: open a song's lyrics / Music DNA for Genius + Wikipedia context.")
        Text("Concert alerts: follow artists; Jay Music surfaces new releases in-app (no paid alert service).")
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
          val text = "My Jay Music top artist: ${topArtists.firstOrNull()?.artist?.name ?: "-"} | Top song: ${topSongs.firstOrNull()?.title ?: "-"} (${topSongs.firstOrNull()?.songCountListened ?: 0} plays). Beat that?"
          context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text)
          }, "Compare with a friend"))
        }) { Text("Friend compare — share my top") }
      } }
    }
    item { Text("Downloaded ${if (lockedArtist != null) "• $lockedArtist" else ""}", style = MaterialTheme.typography.titleMedium) }
    items(filtered.take(100), key = { it.id }) { song ->
      ListItem(
        headlineContent = { Text(song.title) },
        supportingContent = { Text(song.artists.joinToString { it.name }) },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}
