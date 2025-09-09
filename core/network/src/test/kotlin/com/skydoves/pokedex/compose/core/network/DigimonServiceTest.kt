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

package com.skydoves.pokedex.compose.core.network

import com.skydoves.pokedex.compose.core.network.service.DigimonService
import com.skydoves.sandwich.ApiResponse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.hamcrest.CoreMatchers.`is`
import org.hamcrest.MatcherAssert.assertThat
import org.junit.Before
import org.junit.Test
import java.io.IOException

@ExperimentalCoroutinesApi
class DigimonServiceTest : ApiAbstract<DigimonService>() {

  private lateinit var service: DigimonService

  @Before
  fun initService() {
    service = createService(DigimonService::class.java)
  }

  @Throws(IOException::class)
  @Test
  fun fetchDigimonListFromNetworkTest() = runTest {
    enqueueResponse("/DigimonResponse.json")
    val response = service.fetchDigimonList()
    val responseBody = requireNotNull((response as ApiResponse.Success).data)

    assertThat(responseBody.pageable.totalElements, `is`(1422))
    assertThat(responseBody.content[0].nameField, `is`("Agumon"))
    assertThat(responseBody.content[0].href, `is`("https://digi-api.com/api/v1/digimon/1"))
  }

  @Throws(IOException::class)
  @Test
  fun fetchDigimonInfoFromNetworkTest() = runTest {
    enqueueResponse("/Agumon.json")
    val response = service.fetchDigimonInfo(1)
    val responseBody = requireNotNull((response as ApiResponse.Success).data)

    assertThat(responseBody.id, `is`(1))
    assertThat(responseBody.name, `is`("Agumon"))
    assertThat(responseBody.xAntibody, `is`(false))
  }

  @Throws(IOException::class)
  @Test
  fun searchDigimonFromNetworkTest() = runTest {
    enqueueResponse("/DigimonSearchResponse.json")
    val response = service.searchDigimon("Agumon", true)
    val responseBody = requireNotNull((response as ApiResponse.Success).data)

    assertThat(responseBody.content.size, `is`(1))
    assertThat(responseBody.content[0].nameField, `is`("Agumon"))
  }
}
