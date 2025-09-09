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

package com.skydoves.pokedex.compose.core.network.service

import com.skydoves.pokedex.compose.core.model.DigimonInfo
import com.skydoves.pokedex.compose.core.network.model.DigimonResponse
import com.skydoves.sandwich.ApiResponse
import javax.inject.Inject

class DigimonClient @Inject constructor(
  private val digimonService: DigimonService,
) {

  suspend fun fetchDigimonList(page: Int): ApiResponse<DigimonResponse> =
    digimonService.fetchDigimonList(
      page = page,
      pageSize = PAGING_SIZE,
    )

  suspend fun fetchDigimonInfo(id: Int): ApiResponse<DigimonInfo> =
    digimonService.fetchDigimonInfo(
      id = id,
    )

  suspend fun searchDigimon(name: String, exact: Boolean = false): ApiResponse<DigimonResponse> =
    digimonService.searchDigimon(
      name = name,
      exact = exact,
    )

  companion object {
    private const val PAGING_SIZE = 20
  }
}
