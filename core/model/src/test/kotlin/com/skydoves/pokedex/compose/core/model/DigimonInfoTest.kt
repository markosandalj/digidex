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

import org.hamcrest.CoreMatchers.`is`
import org.hamcrest.MatcherAssert.assertThat
import org.junit.Test

class DigimonInfoTest {

  @Test
  fun getIdStringTest() {
    val digimonInfo = createMockDigimonInfo(id = 1)
    assertThat(digimonInfo.getIdString(), `is`("#0001"))
  }

  @Test
  fun getIdStringWithLargeNumberTest() {
    val digimonInfo = createMockDigimonInfo(id = 1422)
    assertThat(digimonInfo.getIdString(), `is`("#1422"))
  }

  @Test
  fun getMainImageUrlTest() {
    val digimonInfo = createMockDigimonInfo()
    assertThat(digimonInfo.getMainImageUrl(), `is`("https://digi-api.com/images/digimon/w/Agumon.png"))
  }

  @Test
  fun getMainImageUrlEmptyTest() {
    val digimonInfo = createMockDigimonInfo(images = emptyList())
    assertThat(digimonInfo.getMainImageUrl(), `is`(""))
  }

  @Test
  fun getPrimaryLevelTest() {
    val digimonInfo = createMockDigimonInfo()
    assertThat(digimonInfo.getPrimaryLevel(), `is`("Rookie"))
  }

  @Test
  fun getPrimaryLevelEmptyTest() {
    val digimonInfo = createMockDigimonInfo(levels = emptyList())
    assertThat(digimonInfo.getPrimaryLevel(), `is`("Unknown"))
  }

  @Test
  fun getPrimaryAttributeTest() {
    val digimonInfo = createMockDigimonInfo()
    assertThat(digimonInfo.getPrimaryAttribute(), `is`("Vaccine"))
  }

  @Test
  fun getPrimaryAttributeEmptyTest() {
    val digimonInfo = createMockDigimonInfo(attributes = emptyList())
    assertThat(digimonInfo.getPrimaryAttribute(), `is`("Unknown"))
  }

  @Test
  fun getPrimaryTypeTest() {
    val digimonInfo = createMockDigimonInfo()
    assertThat(digimonInfo.getPrimaryType(), `is`("Reptile"))
  }

  @Test
  fun getPrimaryTypeEmptyTest() {
    val digimonInfo = createMockDigimonInfo(types = emptyList())
    assertThat(digimonInfo.getPrimaryType(), `is`("Unknown"))
  }

  @Test
  fun getMainDescriptionTest() {
    val digimonInfo = createMockDigimonInfo()
    assertThat(digimonInfo.getMainDescription(), `is`("A Reptile Digimon whose name and design are derived from the onomatopoeia for biting."))
  }

  @Test
  fun getMainDescriptionFallbackTest() {
    val descriptions = listOf(
      DigimonInfo.DigimonDescription("digimon_reference_book", "ja_jp", "Japanese description"),
      DigimonInfo.DigimonDescription("digimon_reference_book", "de_de", "German description")
    )
    val digimonInfo = createMockDigimonInfo(descriptions = descriptions)
    assertThat(digimonInfo.getMainDescription(), `is`("Japanese description"))
  }

  @Test
  fun getMainDescriptionEmptyTest() {
    val digimonInfo = createMockDigimonInfo(descriptions = emptyList())
    assertThat(digimonInfo.getMainDescription(), `is`(""))
  }

  private fun createMockDigimonInfo(
    id: Int = 1,
    name: String = "Agumon",
    xAntibody: Boolean = false,
    images: List<DigimonInfo.DigimonImage> = listOf(
      DigimonInfo.DigimonImage("https://digi-api.com/images/digimon/w/Agumon.png", false)
    ),
    levels: List<DigimonInfo.DigimonLevel> = listOf(
      DigimonInfo.DigimonLevel(1, "Rookie")
    ),
    types: List<DigimonInfo.DigimonType> = listOf(
      DigimonInfo.DigimonType(1, "Reptile")
    ),
    attributes: List<DigimonInfo.DigimonAttribute> = listOf(
      DigimonInfo.DigimonAttribute(2, "Vaccine")
    ),
    fields: List<DigimonInfo.DigimonField> = listOf(
      DigimonInfo.DigimonField(5, "Nature Spirits", "https://digi-api.com/images/etc/fields/Nature_Spirits.png")
    ),
    releaseDate: String? = "1997-06-26",
    descriptions: List<DigimonInfo.DigimonDescription> = listOf(
      DigimonInfo.DigimonDescription(
        "digimon_reference_book",
        "en_us",
        "A Reptile Digimon whose name and design are derived from the onomatopoeia for biting."
      )
    ),
    skills: List<DigimonInfo.DigimonSkill> = listOf(
      DigimonInfo.DigimonSkill(1, "Baby Flame", "Baby Flame", "Spits flame breath from its mouth to attack the opponent.")
    ),
    priorEvolutions: List<DigimonInfo.EvolutionDigimon> = emptyList(),
    nextEvolutions: List<DigimonInfo.EvolutionDigimon> = emptyList()
  ): DigimonInfo {
    return DigimonInfo(
      id = id,
      name = name,
      xAntibody = xAntibody,
      images = images,
      levels = levels,
      types = types,
      attributes = attributes,
      fields = fields,
      releaseDate = releaseDate,
      descriptions = descriptions,
      skills = skills,
      priorEvolutions = priorEvolutions,
      nextEvolutions = nextEvolutions
    )
  }
}
