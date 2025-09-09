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

package com.skydoves.pokedex.compose.core.data.repository.details

import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import com.skydoves.pokedex.compose.core.database.DigimonInfoDao
import com.skydoves.pokedex.compose.core.database.entitiy.mapper.DigimonInfoEntityMapper
import com.skydoves.pokedex.compose.core.model.DigimonInfo
import com.skydoves.pokedex.compose.core.network.Dispatcher
import com.skydoves.pokedex.compose.core.network.PokedexAppDispatchers
import com.skydoves.pokedex.compose.core.network.model.PokemonErrorResponse
import com.skydoves.pokedex.compose.core.network.model.mapper.ErrorResponseMapper
import com.skydoves.pokedex.compose.core.network.service.DigimonClient
import com.skydoves.sandwich.ApiResponse
import com.skydoves.sandwich.map
import com.skydoves.sandwich.onError
import com.skydoves.sandwich.onException
import com.skydoves.sandwich.suspendOnSuccess
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onCompletion
import javax.inject.Inject

@VisibleForTesting
class DetailsRepositoryImpl @Inject constructor(
  private val digimonClient: DigimonClient,
  private val digimonInfoDao: DigimonInfoDao,
  @Dispatcher(PokedexAppDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : DetailsRepository {

  @WorkerThread
  override fun fetchDigimonInfo(id: Int, onComplete: () -> Unit, onError: (String?) -> Unit) =
    flow {
      try {
        val digimonInfo = digimonInfoDao.getDigimonInfo(id)
        if (digimonInfo == null) {
          /**
           * fetches a [DigimonInfo] from the network and getting [ApiResponse] asynchronously.
           * @see [suspendOnSuccess](https://github.com/skydoves/sandwich#apiresponse-extensions-for-coroutines)
           */
          val response = digimonClient.fetchDigimonInfo(id = id)
          response.suspendOnSuccess {
            digimonInfoDao.insertDigimonInfo(DigimonInfoEntityMapper.asEntity(data))
            emit(data)
          }
            // handles the case when the API request gets an error response.
            // e.g., internal server error.
            .onError {
              /** maps the [ApiResponse.Failure.Error] to the [PokemonErrorResponse] using the mapper. */
              map(ErrorResponseMapper) { onError("[Code: $code]: $message") }
            }
            // handles the case when the API request gets an exception response.
            // e.g., network connection error.
            .onException { onError(message) }
        } else {
          emit(DigimonInfoEntityMapper.asDomain(digimonInfo))
        }
      } catch (e: Exception) {
        onError("Failed to fetch Digimon info: ${e.message}")
      }
    }.onCompletion { onComplete() }.flowOn(ioDispatcher)
}
