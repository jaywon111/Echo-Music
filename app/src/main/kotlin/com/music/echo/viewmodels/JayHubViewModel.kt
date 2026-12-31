package echo.music.iad1tya.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import echo.music.iad1tya.constants.SongSortType
import echo.music.iad1tya.db.MusicDatabase
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class JayHubViewModel @Inject constructor(database: MusicDatabase) : ViewModel() {
  // WhileSubscribed, not Lazily: Lazily keeps Room flows collecting for the whole
  // ViewModel lifetime, re-running queries on every DB write (play counts etc.)
  // even when Jay Hub is off-screen. WhileSubscribed stops 5s after leaving.
  // Limits are small: Jay Hub only shows the top artist/song, not 50 rows.
  val downloaded = database.downloadedSongs(SongSortType.CREATE_DATE, true)
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
  val topSongs = database.mostPlayedSongsStats(0, 5, 0, Long.MAX_VALUE)
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
  val topArtists = database.mostPlayedArtists(0, 5, 0, Long.MAX_VALUE)
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
  val firstEvent = database.firstEvent()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
