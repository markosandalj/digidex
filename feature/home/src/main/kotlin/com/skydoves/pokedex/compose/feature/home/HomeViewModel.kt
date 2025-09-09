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

package com.skydoves.pokedex.compose.feature.home

import androidx.compose.runtime.Stable
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.skydoves.pokedex.compose.core.data.repository.home.HomeRepository
import com.skydoves.pokedex.compose.core.model.Digimon
import com.skydoves.pokedex.compose.core.model.DigimonAttribute
import com.skydoves.pokedex.compose.core.model.DigimonLevel
import com.skydoves.pokedex.compose.core.model.FilterState
import com.skydoves.pokedex.compose.core.model.SearchHistoryItem
import com.skydoves.pokedex.compose.core.viewmodel.BaseViewModel
import com.skydoves.pokedex.compose.core.viewmodel.ViewModelStateFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
private val homeRepository: HomeRepository,
) : BaseViewModel() {

  init {
    println("DEBUG: HomeViewModel created")
  }

  internal val uiState: ViewModelStateFlow<HomeUiState> = viewModelStateFlow(HomeUiState.Loading)
  private var isLastPageReached = false

  private val digimonFetchingIndex: MutableStateFlow<Int> = MutableStateFlow(0)
  val digimonList: StateFlow<List<Digimon>> = digimonFetchingIndex.flatMapLatest { page ->
    println("DEBUG: HomeViewModel - fetching page $page")
    homeRepository.fetchDigimonList(
      page = page,
      onStart = {
        println("DEBUG: HomeViewModel - onStart called, setting Loading state")
        uiState.tryEmit(key, HomeUiState.Loading)
      },
      onComplete = {
        println("DEBUG: HomeViewModel - onComplete called, setting Idle state")
        uiState.tryEmit(key, HomeUiState.Idle)
      },
      onLastPageReached = {
        println("DEBUG: HomeViewModel - last page reached")
        isLastPageReached = true
      },
      onError = {
        println("DEBUG: HomeViewModel - onError called: $it")
        uiState.tryEmit(key, HomeUiState.Error(it))
      },
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.Eagerly,
    initialValue = emptyList(),
  )

  // Filter and search state
  private val filterState: MutableStateFlow<FilterState> = MutableStateFlow(FilterState())
  private val searchHistory: MutableStateFlow<List<SearchHistoryItem>> = MutableStateFlow(emptyList())

  // Combined filtered results
  val filteredDigimonList: StateFlow<List<Digimon>> = filterState.flatMapLatest { filter ->
    if (filter.isActive()) {
      homeRepository.getFilteredDigimonList(
        filterState = filter,
        onStart = { uiState.tryEmit(key, HomeUiState.Loading) },
        onComplete = { uiState.tryEmit(key, HomeUiState.Idle) },
        onError = { uiState.tryEmit(key, HomeUiState.Error(it)) },
      )
    } else {
      kotlinx.coroutines.flow.flowOf(emptyList())
    }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyList(),
  )

  val currentFilterState: StateFlow<FilterState> = filterState
  val searchHistoryState: StateFlow<List<SearchHistoryItem>> = searchHistory

  // Favorites
  val favoriteDigimonList: StateFlow<List<Digimon>> = homeRepository.getFavoriteDigimonList()
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  fun fetchNextDigimonList() {
    if (uiState.value != HomeUiState.Loading && !isLastPageReached) {
      digimonFetchingIndex.value++
    }
  }

  fun searchDigimon(query: String) {
    val newFilter = filterState.value.copy(searchQuery = query)
    filterState.value = newFilter

    // Add to search history if query is not empty and not already in history
    if (query.isNotEmpty() && searchHistory.value.none { it.query == query }) {
      val newHistoryItem = SearchHistoryItem(query = query)
      val updatedHistory = (listOf(newHistoryItem) + searchHistory.value).take(10) // Keep last 10 searches
      searchHistory.value = updatedHistory
    }
  }

  fun clearSearch() {
    filterState.value = filterState.value.copy(searchQuery = "")
  }

  fun updateFilter(newFilterState: FilterState) {
    filterState.value = newFilterState
  }

  fun clearAllFilters() {
    filterState.value = FilterState()
  }

  fun toggleLevel(level: DigimonLevel) {
    val currentLevels = filterState.value.selectedLevels.toMutableSet()
    if (currentLevels.contains(level)) {
      currentLevels.remove(level)
    } else {
      currentLevels.add(level)
    }
    filterState.value = filterState.value.copy(selectedLevels = currentLevels)
  }

  fun toggleAttribute(attribute: DigimonAttribute) {
    val currentAttributes = filterState.value.selectedAttributes.toMutableSet()
    if (currentAttributes.contains(attribute)) {
      currentAttributes.remove(attribute)
    } else {
      currentAttributes.add(attribute)
    }
    filterState.value = filterState.value.copy(selectedAttributes = currentAttributes)
  }

  fun toggleType(type: String) {
    val currentTypes = filterState.value.selectedTypes.toMutableSet()
    if (currentTypes.contains(type)) {
      currentTypes.remove(type)
    } else {
      currentTypes.add(type)
    }
    filterState.value = filterState.value.copy(selectedTypes = currentTypes)
  }

  fun toggleXAntibody() {
    filterState.value = filterState.value.copy(showXAntibodyOnly = !filterState.value.showXAntibodyOnly)
  }

  fun clearSearchHistory() {
    searchHistory.value = emptyList()
  }

  fun removeFromSearchHistory(item: SearchHistoryItem) {
    searchHistory.value = searchHistory.value.filter { it != item }
  }

  fun addToFavorites(digimon: Digimon) {
    viewModelScope.launch {
      homeRepository.addToFavorites(digimon)
    }
  }

  fun removeFromFavorites(digimonId: Int) {
    viewModelScope.launch {
      homeRepository.removeFromFavorites(digimonId)
    }
  }

  fun toggleFavorite(digimon: Digimon) {
    viewModelScope.launch {
      if (homeRepository.isFavorite(digimon.id)) {
        homeRepository.removeFromFavorites(digimon.id)
      } else {
        homeRepository.addToFavorites(digimon)
      }
    }
  }
}

@Stable
internal sealed interface HomeUiState {

  data object Idle : HomeUiState

  data object Loading : HomeUiState

  data class Error(val message: String?) : HomeUiState
}
