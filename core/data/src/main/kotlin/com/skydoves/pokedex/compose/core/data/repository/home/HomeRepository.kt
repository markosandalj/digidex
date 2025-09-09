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

package com.skydoves.pokedex.compose.core.data.repository.home

import androidx.annotation.WorkerThread
import com.skydoves.pokedex.compose.core.model.Digimon
import com.skydoves.pokedex.compose.core.model.FilterState
import kotlinx.coroutines.flow.Flow

interface HomeRepository {

  @WorkerThread
  fun fetchDigimonList(
    page: Int,
    onStart: () -> Unit,
    onComplete: () -> Unit,
    onLastPageReached: () -> Unit,
    onError: (String?) -> Unit,
  ): Flow<List<Digimon>>

  @WorkerThread
  fun searchDigimon(
    name: String,
    onStart: () -> Unit,
    onComplete: () -> Unit,
    onError: (String?) -> Unit,
  ): Flow<List<Digimon>>

  @WorkerThread
  fun getFilteredDigimonList(
    filterState: FilterState,
    onStart: () -> Unit,
    onComplete: () -> Unit,
    onError: (String?) -> Unit,
  ): Flow<List<Digimon>>

  @WorkerThread
  fun getFavoriteDigimonList(): Flow<List<Digimon>>

  @WorkerThread
  suspend fun addToFavorites(digimon: Digimon)

  @WorkerThread
  suspend fun removeFromFavorites(digimonId: Int)

  @WorkerThread
  suspend fun isFavorite(digimonId: Int): Boolean

  @WorkerThread
  suspend fun getFavoriteCount(): Int
}
