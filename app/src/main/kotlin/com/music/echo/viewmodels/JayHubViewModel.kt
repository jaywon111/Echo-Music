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
  val downloaded = database.downloadedSongs(SongSortType.CREATE_DATE, true)
    .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
  val topSongs = database.mostPlayedSongsStats(0, 50, 0, Long.MAX_VALUE)
    .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
  val topArtists = database.mostPlayedArtists(0, 50, 0, Long.MAX_VALUE)
    .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
  val firstEvent = database.firstEvent()
    .stateIn(viewModelScope, SharingStarted.Lazily, null)
}
