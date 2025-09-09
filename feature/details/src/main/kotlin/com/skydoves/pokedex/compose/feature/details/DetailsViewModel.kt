/*
 * Designed and developed by 2024 skydoves (Jaewoong Eum)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.skydoves.pokedex.compose.feature.details

import android.util.Log
import androidx.compose.runtime.Stable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.skydoves.pokedex.compose.core.data.repository.details.DetailsRepository
import com.skydoves.pokedex.compose.core.model.Digimon
import com.skydoves.pokedex.compose.core.model.DigimonInfo
import com.skydoves.pokedex.compose.core.viewmodel.BaseViewModel
import com.skydoves.pokedex.compose.core.viewmodel.ViewModelStateFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(
  detailsRepository: DetailsRepository,
  savedStateHandle: SavedStateHandle,
) : BaseViewModel() {

  internal val uiState: ViewModelStateFlow<DetailsUiState> =
    viewModelStateFlow(DetailsUiState.Loading)

  val digimon = savedStateHandle.getStateFlow<Digimon?>("digimon", null)
    .onEach { digimon ->
      Log.d("DetailsViewModel", "Digimon received: ${digimon?.name} (id: ${digimon?.id})")
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = null,
    )

  val digimonInfo: StateFlow<DigimonInfo?> =
    digimon.filterNotNull().flatMapLatest { digimon ->
      Log.d("DetailsViewModel", "Fetching DigimonInfo for id: ${digimon.id}")
      // Set loading state when starting to fetch
      uiState.tryEmit(key, DetailsUiState.Loading)
      detailsRepository.fetchDigimonInfo(
        id = digimon.id,
        onComplete = {
          Log.d("DetailsViewModel", "Fetch completed for id: ${digimon.id}")
          uiState.tryEmit(key, DetailsUiState.Idle)
        },
        onError = { error ->
          Log.e("DetailsViewModel", "Fetch error for id: ${digimon.id}, error: $error")
          uiState.tryEmit(key, DetailsUiState.Error(error))
        },
      )
    }.onEach { digimonInfo ->
      Log.d("DetailsViewModel", "DigimonInfo emitted: ${digimonInfo?.name} (skills: ${digimonInfo?.skills?.size})")
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = null,
    )
}

@Stable
internal sealed interface DetailsUiState {

  data object Idle : DetailsUiState

  data object Loading : DetailsUiState

  data class Error(val message: String?) : DetailsUiState
}
