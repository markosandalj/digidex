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
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface DigimonService {

  @GET("digimon")
  suspend fun fetchDigimonList(
    @Query("page") page: Int = 0,
    @Query("pageSize") pageSize: Int = 20,
  ): ApiResponse<DigimonResponse>

  @GET("digimon/{id}")
  suspend fun fetchDigimonInfo(@Path("id") id: Int): ApiResponse<DigimonInfo>

  @GET("digimon")
  suspend fun searchDigimon(
    @Query("name") name: String,
    @Query("exact") exact: Boolean = false,
  ): ApiResponse<DigimonResponse>
}
