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

package com.skydoves.pokedex.compose.core.database.entitiy

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.skydoves.pokedex.compose.core.model.DigimonInfo

@Entity(tableName = "DigimonInfo")
data class DigimonInfoEntity(
  @PrimaryKey val id: Int,
  val name: String,
  val xAntibody: Boolean,
  val images: List<DigimonInfo.DigimonImage>,
  val levels: List<DigimonInfo.DigimonLevel>,
  val types: List<DigimonInfo.DigimonType>,
  val attributes: List<DigimonInfo.DigimonAttribute>,
  val fields: List<DigimonInfo.DigimonField>,
  val releaseDate: String?,
  val descriptions: List<DigimonInfo.DigimonDescription>,
  val skills: List<DigimonInfo.DigimonSkill>,
  val priorEvolutions: List<DigimonInfo.EvolutionDigimon>,
  val nextEvolutions: List<DigimonInfo.EvolutionDigimon>,
)
