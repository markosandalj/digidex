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

package com.skydoves.pokedex.compose.core.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class DigimonInfo(
  @SerialName(value = "id") val id: Int,
  @SerialName(value = "name") val name: String,
  @SerialName(value = "xAntibody") val xAntibody: Boolean,
  @SerialName(value = "images") val images: List<DigimonImage>,
  @SerialName(value = "levels") val levels: List<DigimonLevel>,
  @SerialName(value = "types") val types: List<DigimonType>,
  @SerialName(value = "attributes") val attributes: List<DigimonAttribute>,
  @SerialName(value = "fields") val fields: List<DigimonField>,
  @SerialName(value = "releaseDate") val releaseDate: String?,
  @SerialName(value = "descriptions") val descriptions: List<DigimonDescription>,
  @SerialName(value = "skills") val skills: List<DigimonSkill>,
  @SerialName(value = "priorEvolutions") val priorEvolutions: List<EvolutionDigimon>,
  @SerialName(value = "nextEvolutions") val nextEvolutions: List<EvolutionDigimon>,
) {
  @Serializable
  data class DigimonImage(
    @SerialName(value = "href") val href: String,
    @SerialName(value = "transparent") val transparent: Boolean,
  )

  @Serializable
  data class DigimonLevel(
    @SerialName(value = "id") val id: Int,
    @SerialName(value = "level") val level: String,
  )

  @Serializable
  data class DigimonType(
    @SerialName(value = "id") val id: Int,
    @SerialName(value = "type") val type: String,
  )

  @Serializable
  data class DigimonAttribute(
    @SerialName(value = "id") val id: Int,
    @SerialName(value = "attribute") val attribute: String,
  )

  @Serializable
  data class DigimonField(
    @SerialName(value = "id") val id: Int,
    @SerialName(value = "field") val field: String,
    @SerialName(value = "image") val image: String,
  )

  @Serializable
  data class DigimonDescription(
    @SerialName(value = "origin") val origin: String,
    @SerialName(value = "language") val language: String,
    @SerialName(value = "description") val description: String,
  )

  @Serializable
  data class DigimonSkill(
    @SerialName(value = "id") val id: Int,
    @SerialName(value = "skill") val skill: String,
    @SerialName(value = "translation") val translation: String,
    @SerialName(value = "description") val description: String,
  )

  @Serializable
  data class EvolutionDigimon(
    @SerialName(value = "id") val id: Int,
    @SerialName(value = "digimon") val digimon: String,
    @SerialName(value = "condition") val condition: String?,
    @SerialName(value = "image") val image: String,
    @SerialName(value = "url") val url: String,
  )

  fun getIdString(): String = String.format("#%04d", id)
  fun getMainImageUrl(): String = images.firstOrNull()?.href ?: ""
  fun getPrimaryLevel(): String = levels.firstOrNull()?.level ?: "Unknown"
  fun getPrimaryAttribute(): String = attributes.firstOrNull()?.attribute ?: "Unknown"
  fun getPrimaryType(): String = types.firstOrNull()?.type ?: "Unknown"
  fun getMainDescription(): String = descriptions.firstOrNull { it.language == "en_us" }?.description
    ?: descriptions.firstOrNull()?.description ?: ""
}
