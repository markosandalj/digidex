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
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kmpalette.palette.graphics.Palette
import com.skydoves.landscapist.ImageOptions
import com.skydoves.landscapist.components.rememberImageComponent
import com.skydoves.landscapist.glide.GlideImage
import com.skydoves.landscapist.palette.PalettePlugin
import com.skydoves.landscapist.palette.rememberPaletteState
import com.skydoves.pokedex.compose.core.data.repository.details.FakeDetailsRepository
import com.skydoves.pokedex.compose.core.designsystem.component.PokedexCircularProgress
import com.skydoves.pokedex.compose.core.designsystem.component.PokedexText
import com.skydoves.pokedex.compose.core.designsystem.component.pokedexSharedElement
import com.skydoves.pokedex.compose.core.designsystem.theme.PokedexTheme
import com.skydoves.pokedex.compose.core.model.Digimon
import com.skydoves.pokedex.compose.core.model.DigimonInfo
import com.skydoves.pokedex.compose.core.navigation.PokedexScreen
import com.skydoves.pokedex.compose.core.navigation.boundsTransform
import com.skydoves.pokedex.compose.core.navigation.currentComposeNavigator
import com.skydoves.pokedex.compose.core.preview.PokedexPreviewTheme
import com.skydoves.pokedex.compose.core.preview.PreviewUtils
import com.skydoves.pokedex.compose.designsystem.R

@Composable
fun SharedTransitionScope.DigimonDetailsHeader(
  animatedVisibilityScope: AnimatedVisibilityScope,
  digimon: Digimon?,
  digimonInfo: DigimonInfo?,
  onPaletteLoaded: (Palette) -> Unit,
  backgroundBrush: Brush,
) {
  val composeNavigator = currentComposeNavigator
  val shape = RoundedCornerShape(
    topStart = 0.dp,
    topEnd = 0.dp,
    bottomStart = 64.dp,
    bottomEnd = 64.dp,
  )

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(290.dp)
      .shadow(elevation = 9.dp, shape = shape)
      .background(brush = backgroundBrush, shape = shape),
  ) {
    Row(
      modifier = Modifier
        .padding(12.dp)
        .statusBarsPadding(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        modifier = Modifier
          .padding(end = 6.dp)
          .clickable { composeNavigator.navigateUp() },
        painter = painterResource(id = R.drawable.ic_arrow),
        tint = PokedexTheme.colors.absoluteWhite,
        contentDescription = null,
      )

      Text(
        modifier = Modifier.padding(horizontal = 10.dp),
        text = digimon?.name.orEmpty(),
        color = PokedexTheme.colors.absoluteWhite,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
      )

      if (digimonInfo?.xAntibody == true) {
        Text(
          modifier = Modifier
            .background(
              color = Color.Red,
              shape = RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
          text = "X-Antibody",
          color = Color.White,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    PokedexText(
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(12.dp)
        .statusBarsPadding(),
      text = digimonInfo?.getIdString().orEmpty(),
      previewText = "#0001",
      color = PokedexTheme.colors.absoluteWhite,
      fontWeight = FontWeight.Bold,
      fontSize = 18.sp,
    )

    GlideImage(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 20.dp)
        .size(190.dp)
        .pokedexSharedElement(
          isLocalInspectionMode = LocalInspectionMode.current,
          state = rememberSharedContentState(key = "image-${digimon?.name}"),
          animatedVisibilityScope = animatedVisibilityScope,
          boundsTransform = boundsTransform,
        ),
      imageModel = { digimon?.imageUrl },
      imageOptions = ImageOptions(contentScale = ContentScale.Inside),
      component = rememberImageComponent {
        if (!LocalInspectionMode.current) {
          +PalettePlugin(
            imageModel = digimon?.imageUrl,
            useCache = true,
            paletteLoadedListener = { onPaletteLoaded.invoke(it) },
          )
        }
      },
      previewPlaceholder = painterResource(
        id = R.drawable.pokemon_preview,
      ),
    )
  }

  PokedexText(
    modifier = Modifier
      .padding(top = 24.dp)
      .fillMaxWidth()
      .pokedexSharedElement(
        isLocalInspectionMode = LocalInspectionMode.current,
        state = rememberSharedContentState(key = "name-${digimon?.name}"),
        animatedVisibilityScope = animatedVisibilityScope,
        boundsTransform = boundsTransform,
      ),
    text = digimon?.name.orEmpty(),
    previewText = "Agumon",
    color = PokedexTheme.colors.black,
    fontWeight = FontWeight.Bold,
    textAlign = TextAlign.Center,
    fontSize = 36.sp,
  )
}

@Composable
internal fun DigimonDetailsInfo(digimonInfo: DigimonInfo) {
  // Basic info section
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 14.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
  ) {
    // Level
    Text(
      modifier = Modifier
        .background(
          color = Color(0xFF4CAF50),
          shape = RoundedCornerShape(64.dp),
        )
        .padding(horizontal = 16.dp, vertical = 4.dp),
      text = digimonInfo.getPrimaryLevel(),
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      color = Color.White,
      maxLines = 1,
      fontSize = 14.sp,
    )

    // Attribute
    Text(
      modifier = Modifier
        .background(
          color = Color(0xFF2196F3),
          shape = RoundedCornerShape(64.dp),
        )
        .padding(horizontal = 16.dp, vertical = 4.dp),
      text = digimonInfo.getPrimaryAttribute(),
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      color = Color.White,
      maxLines = 1,
      fontSize = 14.sp,
    )

    // Type
    Text(
      modifier = Modifier
        .background(
          color = Color(0xFF9C27B0),
          shape = RoundedCornerShape(64.dp),
        )
        .padding(horizontal = 16.dp, vertical = 4.dp),
      text = digimonInfo.getPrimaryType(),
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      color = Color.White,
      maxLines = 1,
      fontSize = 14.sp,
    )
  }

  // Description
  if (digimonInfo.getMainDescription().isNotEmpty()) {
    Text(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 16.dp),
      text = digimonInfo.getMainDescription(),
      color = PokedexTheme.colors.black,
      fontSize = 16.sp,
      textAlign = TextAlign.Center,
    )
  }

  // Fields
  if (digimonInfo.fields.isNotEmpty()) {
    Text(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 16.dp, bottom = 8.dp),
      text = "Fields",
      textAlign = TextAlign.Center,
      color = PokedexTheme.colors.black,
      fontWeight = FontWeight.Bold,
      fontSize = 18.sp,
    )

    LazyRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
      items(digimonInfo.fields) { field ->
        Card(
          modifier = Modifier.padding(4.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
          Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = field.field,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun DigimonSkillsList(digimonInfo: DigimonInfo) {
  if (digimonInfo.skills.isNotEmpty()) {
    Text(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 22.dp, bottom = 16.dp),
      text = "Skills & Attacks",
      textAlign = TextAlign.Center,
      color = PokedexTheme.colors.black,
      fontWeight = FontWeight.Bold,
      fontSize = 21.sp,
    )

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
      digimonInfo.skills.forEach { skill ->
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = skill.skill,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
              color = PokedexTheme.colors.black,
            )
            if (skill.translation != skill.skill) {
              Text(
                text = skill.translation,
                fontSize = 14.sp,
                color = PokedexTheme.colors.black.copy(alpha = 0.7f),
              )
            }
            Text(
              text = skill.description,
              fontSize = 14.sp,
              color = PokedexTheme.colors.black.copy(alpha = 0.8f),
              modifier = Modifier.padding(top = 4.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun DigimonEvolutionChain(digimonInfo: DigimonInfo) {
  val hasEvolutions = digimonInfo.priorEvolutions.isNotEmpty() || digimonInfo.nextEvolutions.isNotEmpty()

  if (hasEvolutions) {
    Text(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 22.dp, bottom = 16.dp),
      text = "Evolution Chain",
      textAlign = TextAlign.Center,
      color = PokedexTheme.colors.black,
      fontWeight = FontWeight.Bold,
      fontSize = 21.sp,
    )

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
      // Prior evolutions
      if (digimonInfo.priorEvolutions.isNotEmpty()) {
        Text(
          text = "Previous Forms",
          fontWeight = FontWeight.Medium,
          fontSize = 16.sp,
          modifier = Modifier.padding(bottom = 8.dp),
        )
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(digimonInfo.priorEvolutions) { evolution ->
            EvolutionCard(evolution = evolution)
          }
        }
      }

      // Next evolutions
      if (digimonInfo.nextEvolutions.isNotEmpty()) {
        Text(
          text = "Next Forms",
          fontWeight = FontWeight.Medium,
          fontSize = 16.sp,
          modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
        )
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(digimonInfo.nextEvolutions) { evolution ->
            EvolutionCard(evolution = evolution)
          }
        }
      }
    }
  }
}

@Composable
internal fun EvolutionCard(evolution: DigimonInfo.EvolutionDigimon) {
  val composeNavigator = currentComposeNavigator

  Card(
    modifier = Modifier
      .size(width = 120.dp, height = 140.dp)
      .clickable {
        // Navigate to the evolved Digimon's details
        val evolutionDigimon = Digimon(
          nameField = evolution.digimon,
          href = evolution.url,
          image = evolution.image,
        )
        composeNavigator.navigate(PokedexScreen.Details(digimon = evolutionDigimon))
      },
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      GlideImage(
        modifier = Modifier.size(80.dp),
        imageModel = { evolution.image },
        imageOptions = ImageOptions(contentScale = ContentScale.Inside),
        previewPlaceholder = painterResource(id = R.drawable.pokemon_preview),
      )

      Text(
        text = evolution.digimon,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center,
        maxLines = 1,
      )

      evolution.condition?.let { condition ->
        Text(
          text = condition,
          fontSize = 10.sp,
          color = PokedexTheme.colors.black.copy(alpha = 0.6f),
          textAlign = TextAlign.Center,
          maxLines = 1,
        )
      }
    }
  }
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DigimonDetailsPreview() {
  PokedexPreviewTheme {
    SharedTransitionScope {
      androidx.compose.animation.AnimatedVisibility(visible = true, label = "") {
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

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DigimonDetailsInfoPreview() {
  PokedexPreviewTheme {
    DigimonDetailsInfo(digimonInfo = PreviewUtils.mockDigimonInfo())
  }
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DigimonSkillsListPreview() {
  PokedexPreviewTheme {
    DigimonSkillsList(digimonInfo = PreviewUtils.mockDigimonInfo())
  }
}
