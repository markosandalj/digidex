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

import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import com.skydoves.pokedex.compose.core.database.DigimonDao
import com.skydoves.pokedex.compose.core.database.DigimonInfoDao
import com.skydoves.pokedex.compose.core.database.FavoriteDigimonDao
import com.skydoves.pokedex.compose.core.database.entitiy.FavoriteDigimonEntity
import com.skydoves.pokedex.compose.core.database.entitiy.mapper.DigimonInfoEntityMapper
import com.skydoves.pokedex.compose.core.database.entitiy.mapper.asDomain
import com.skydoves.pokedex.compose.core.database.entitiy.mapper.asEntity
import com.skydoves.pokedex.compose.core.model.Digimon
import com.skydoves.pokedex.compose.core.model.DigimonAttribute
import com.skydoves.pokedex.compose.core.model.DigimonLevel
import com.skydoves.pokedex.compose.core.model.FilterState
import com.skydoves.pokedex.compose.core.network.Dispatcher
import com.skydoves.pokedex.compose.core.network.PokedexAppDispatchers
import com.skydoves.pokedex.compose.core.network.service.DigimonClient
import com.skydoves.sandwich.ApiResponse
import com.skydoves.sandwich.message
import com.skydoves.sandwich.onFailure
import com.skydoves.sandwich.suspendOnSuccess
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

@VisibleForTesting
class HomeRepositoryImpl @Inject constructor(
  private val digimonClient: DigimonClient,
  private val digimonDao: DigimonDao,
  private val digimonInfoDao: DigimonInfoDao,
  private val favoriteDigimonDao: FavoriteDigimonDao,
  @Dispatcher(PokedexAppDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : HomeRepository {

  @WorkerThread
  override fun fetchDigimonList(
    page: Int,
    onStart: () -> Unit,
    onComplete: () -> Unit,
    onLastPageReached: () -> Unit,
    onError: (String?) -> Unit,
  ) = flow {
    try {
      println("DEBUG: Starting fetchDigimonList for page $page")
      var digimons = digimonDao.getDigimonList(page).asDomain()
      println("DEBUG: Found ${digimons.size} cached digimons for page $page")

      if (digimons.isEmpty()) {
        println("DEBUG: No cached data, making network request for page $page")
        /**
         * fetches a list of [Digimon] from the network and getting [ApiResponse] asynchronously.
         * @see [suspendOnSuccess](https://github.com/skydoves/sandwich#apiresponse-extensions-for-coroutines)
         */
        try {
          // Add timeout wrapper for emulator compatibility
          val response = withTimeout(15000) { // 15 second timeout
            digimonClient.fetchDigimonList(page = page)
          }
          println("DEBUG: Network response received for page $page")

          response.suspendOnSuccess {
            println("DEBUG: Network request successful, got ${data.content.size} digimons")
            if (data.pageable.nextPage == null) {
              onLastPageReached()
            }

            digimons = data.content
            digimons.forEach { digimon -> digimon.page = page }
            digimonDao.insertDigimonList(digimons.asEntity())
            emit(digimonDao.getAllDigimonList(page).asDomain())
            println("DEBUG: Successfully emitted ${digimons.size} digimons")
          }.onFailure { // handles the all error cases from the API request fails.
            println("DEBUG: Network request failed: ${message()}")
            onError("Network error: ${message()}")
          }
        } catch (e: TimeoutCancellationException) {
          println("DEBUG: Network request timed out after 15 seconds")
          onError("Network timeout - check your connection")
        }
      } else {
        println("DEBUG: Using cached data, emitting ${digimons.size} digimons")
        emit(digimonDao.getAllDigimonList(page).asDomain())
      }
    } catch (e: Exception) {
      println("DEBUG: Exception in fetchDigimonList: ${e.message}")
      e.printStackTrace()
      onError("Failed to fetch digimon list: ${e.message}")
    }
  }.onStart {
    println("DEBUG: Flow started for page $page")
    onStart()
  }.onCompletion {
    println("DEBUG: Flow completed for page $page")
    onComplete()
  }.flowOn(ioDispatcher)

  @WorkerThread
  override fun searchDigimon(
    name: String,
    onStart: () -> Unit,
    onComplete: () -> Unit,
    onError: (String?) -> Unit,
  ) = flow {
    // First try local search
    val localResults = digimonDao.searchDigimon(name).asDomain()
    if (localResults.isNotEmpty()) {
      emit(localResults)
    } else {
      // If no local results, search via API
      val response = digimonClient.searchDigimon(name = name, exact = false)
      response.suspendOnSuccess {
        val searchResults = data.content
        // Cache search results
        if (searchResults.isNotEmpty()) {
          digimonDao.insertDigimonList(searchResults.asEntity())
        }
        emit(searchResults)
      }.onFailure {
        onError(message())
      }
    }
  }.onStart { onStart() }.onCompletion { onComplete() }.flowOn(ioDispatcher)

  @WorkerThread
  override fun getFilteredDigimonList(
    filterState: FilterState,
    onStart: () -> Unit,
    onComplete: () -> Unit,
    onError: (String?) -> Unit,
  ) = flow {
    try {
      // Get all cached Digimon and their info for filtering
      val allDigimon = digimonDao.getAllDigimon().asDomain()
      val allDigimonInfo = digimonInfoDao.getAllDigimonInfo()
        .map { DigimonInfoEntityMapper.asDomain(it) }

      // Apply filters locally
      val filteredDigimon = allDigimon.filter { digimon ->
        // Find corresponding DigimonInfo for detailed filtering
        val digimonInfo = allDigimonInfo.find { it.id == digimon.id }

        // Apply name filter
        val nameMatches = if (filterState.searchQuery.isEmpty()) {
          true
        } else {
          digimon.name.contains(filterState.searchQuery, ignoreCase = true)
        }

        // Apply level filter
        val levelMatches = if (filterState.selectedLevels.isEmpty()) {
          true
        } else {
          digimonInfo?.let { info ->
            val primaryLevel = DigimonLevel.fromString(info.getPrimaryLevel())
            filterState.selectedLevels.contains(primaryLevel)
          } ?: false
        }

        // Apply attribute filter
        val attributeMatches = if (filterState.selectedAttributes.isEmpty()) {
          true
        } else {
          digimonInfo?.let { info ->
            val primaryAttribute = DigimonAttribute.fromString(info.getPrimaryAttribute())
            filterState.selectedAttributes.contains(primaryAttribute)
          } ?: false
        }

        // Apply type filter
        val typeMatches = if (filterState.selectedTypes.isEmpty()) {
          true
        } else {
          digimonInfo?.let { info ->
            val primaryType = info.getPrimaryType()
            filterState.selectedTypes.contains(primaryType)
          } ?: false
        }

        // Apply X-Antibody filter
        val xAntibodyMatches = if (!filterState.showXAntibodyOnly) {
          true
        } else {
          digimonInfo?.xAntibody == true
        }

        nameMatches && levelMatches && attributeMatches && typeMatches && xAntibodyMatches
      }

      emit(filteredDigimon)
    } catch (e: Exception) {
      onError(e.message)
    }
  }.onStart { onStart() }.onCompletion { onComplete() }.flowOn(ioDispatcher)

  @WorkerThread
  override fun getFavoriteDigimonList(): Flow<List<Digimon>> =
    favoriteDigimonDao.getAllFavorites().map { favoriteEntities ->
      favoriteEntities.map { favorite ->
        Digimon(
          nameField = favorite.digimonName,
          href = favorite.digimonHref,
          image = favorite.digimonImage,
        )
      }
    }.flowOn(ioDispatcher)

  @WorkerThread
  override suspend fun addToFavorites(digimon: Digimon) {
    val favoriteEntity = FavoriteDigimonEntity(
      digimonId = digimon.id,
      digimonName = digimon.nameField,
      digimonHref = digimon.href,
      digimonImage = digimon.image,
    )
    favoriteDigimonDao.addFavorite(favoriteEntity)
  }

  @WorkerThread
  override suspend fun removeFromFavorites(digimonId: Int) {
    favoriteDigimonDao.removeFavoriteById(digimonId)
  }

  @WorkerThread
  override suspend fun isFavorite(digimonId: Int): Boolean {
    return favoriteDigimonDao.isFavorite(digimonId)
  }

  @WorkerThread
  override suspend fun getFavoriteCount(): Int {
    return favoriteDigimonDao.getFavoriteCount()
  }
}
