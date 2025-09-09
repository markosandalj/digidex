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

class DigimonTest {

  @Test
  fun nameTest() {
    val digimon = Digimon(
      nameField = "Agumon",
      href = "https://digi-api.com/api/v1/digimon/1",
      image = "https://digi-api.com/images/digimon/w/Agumon.png"
    )
    assertThat(digimon.name, `is`("Agumon"))
  }

  @Test
  fun idFromHrefTest() {
    val digimon = Digimon(
      nameField = "Agumon",
      href = "https://digi-api.com/api/v1/digimon/1/",
      image = null
    )
    assertThat(digimon.id, `is`(1))
  }

  @Test
  fun idFromHrefWithoutTrailingSlashTest() {
    val digimon = Digimon(
      nameField = "Greymon",
      href = "https://digi-api.com/api/v1/digimon/2",
      image = null
    )
    assertThat(digimon.id, `is`(2))
  }

  @Test
  fun idFromInvalidHrefTest() {
    val digimon = Digimon(
      nameField = "TestDigimon",
      href = "https://digi-api.com/api/v1/digimon/invalid/",
      image = null
    )
    assertThat(digimon.id, `is`(0))
  }

  @Test
  fun imageUrlWithProvidedImageTest() {
    val digimon = Digimon(
      nameField = "Agumon",
      href = "https://digi-api.com/api/v1/digimon/1",
      image = "https://digi-api.com/images/digimon/w/Agumon.png"
    )
    assertThat(digimon.imageUrl, `is`("https://digi-api.com/images/digimon/w/Agumon.png"))
  }

  @Test
  fun imageUrlWithoutProvidedImageTest() {
    val digimon = Digimon(
      nameField = "Agumon",
      href = "https://digi-api.com/api/v1/digimon/1",
      image = null
    )
    assertThat(digimon.imageUrl, `is`("https://digi-api.com/images/digimon/w/Agumon.png"))
  }

  @Test
  fun imageUrlFallbackTest() {
    val digimon = Digimon(
      nameField = "Test Digimon",
      href = "https://digi-api.com/api/v1/digimon/999",
      image = null
    )
    assertThat(digimon.imageUrl, `is`("https://digi-api.com/images/digimon/w/Test Digimon.png"))
  }
}
