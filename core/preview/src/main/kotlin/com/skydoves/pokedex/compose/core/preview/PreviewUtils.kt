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

package com.skydoves.pokedex.compose.core.preview

import com.skydoves.pokedex.compose.core.model.Digimon
import com.skydoves.pokedex.compose.core.model.DigimonInfo

object PreviewUtils {

  fun mockDigimon() = Digimon(
    page = 0,
    nameField = "Agumon",
    href = "https://digi-api.com/api/v1/digimon/1",
    image = "https://digi-api.com/images/digimon/w/Agumon.png",
  )

  fun mockDigimonList() = List(10) {
    Digimon(page = 0, nameField = "Agumon$it", href = "https://digi-api.com/api/v1/digimon/$it", image = null)
  }

  fun mockDigimonInfo() = DigimonInfo(
    id = 1,
    name = "Agumon",
    xAntibody = false,
    images = listOf(
      DigimonInfo.DigimonImage("https://digi-api.com/images/digimon/w/Agumon.png", false)
    ),
    levels = listOf(
      DigimonInfo.DigimonLevel(1, "Rookie")
    ),
    types = listOf(
      DigimonInfo.DigimonType(1, "Reptile")
    ),
    attributes = listOf(
      DigimonInfo.DigimonAttribute(2, "Vaccine")
    ),
    fields = listOf(
      DigimonInfo.DigimonField(5, "Nature Spirits", "https://digi-api.com/images/etc/fields/Nature_Spirits.png")
    ),
    releaseDate = "1997-06-26",
    descriptions = listOf(
      DigimonInfo.DigimonDescription("digimon_reference_book", "en_us", "A Reptile Digimon.")
    ),
    skills = listOf(
      DigimonInfo.DigimonSkill(1, "Baby Flame", "Baby Flame", "Spits flame breath from its mouth.")
    ),
    priorEvolutions = emptyList(),
    nextEvolutions = emptyList(),
  )
}
