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

package com.skydoves.pokedex.compose.feature.details

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skydoves.landscapist.palette.rememberPaletteState
import com.skydoves.pokedex.compose.core.data.repository.details.FakeDetailsRepository
import com.skydoves.pokedex.compose.core.designsystem.component.PokedexCircularProgress
import com.skydoves.pokedex.compose.core.designsystem.theme.PokedexTheme
import com.skydoves.pokedex.compose.core.preview.PokedexPreviewTheme

@Composable
fun SharedTransitionScope.PokedexDetails(
  animatedVisibilityScope: AnimatedVisibilityScope,
  detailsViewModel: DetailsViewModel = hiltViewModel(),
) {
  val uiState by detailsViewModel.uiState.collectAsStateWithLifecycle()
  val digimon by detailsViewModel.digimon.collectAsStateWithLifecycle()
  val digimonInfo by detailsViewModel.digimonInfo.collectAsStateWithLifecycle()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .testTag("DigimonDetails"),
  ) {

    var palette by rememberPaletteState()
    val backgroundBrush by palette.paletteBackgroundBrush()

    DigimonDetailsHeader(
      animatedVisibilityScope = animatedVisibilityScope,
      digimon = digimon,
      digimonInfo = digimonInfo,
      onPaletteLoaded = { palette = it },
      backgroundBrush = backgroundBrush
    )

    digimonInfo?.let { info ->
      DigimonDetailsInfo(digimonInfo = info)
      DigimonSkillsList(digimonInfo = info)
      DigimonEvolutionChain(digimonInfo = info)
    } ?: run {
      // Only show loading when we don't have digimonInfo yet
      if (uiState == DetailsUiState.Loading) {
        Box(modifier = Modifier.fillMaxSize()) {
          PokedexCircularProgress()
        }
      } else if (uiState is DetailsUiState.Error) {
        // Show error state
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = (uiState as? DetailsUiState.Error)?.message ?: "Failed to load Digimon details",
            color = PokedexTheme.colors.black,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}



@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PokedexDetailsPreview() {
  PokedexPreviewTheme {
    SharedTransitionScope {
      AnimatedVisibility(visible = true, label = "") {
        PokedexDetails(
          animatedVisibilityScope = this,
          detailsViewModel = DetailsViewModel(
            detailsRepository = FakeDetailsRepository(),
            savedStateHandle = SavedStateHandle(),
          ),
        )
      }
    }
  }
}
