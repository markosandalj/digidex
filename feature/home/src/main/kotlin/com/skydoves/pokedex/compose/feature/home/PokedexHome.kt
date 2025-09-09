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

package com.skydoves.pokedex.compose.feature.home

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kmpalette.palette.graphics.Palette
import com.skydoves.landscapist.ImageOptions
import com.skydoves.landscapist.components.rememberImageComponent
import com.skydoves.landscapist.glide.GlideImage
import com.skydoves.landscapist.palette.PalettePlugin
import com.skydoves.landscapist.palette.rememberPaletteState
import com.skydoves.pokedex.compose.core.data.repository.home.FakeHomeRepository
import com.skydoves.pokedex.compose.core.designsystem.component.PokedexAppBar
import com.skydoves.pokedex.compose.core.designsystem.component.PokedexCircularProgress
import com.skydoves.pokedex.compose.core.designsystem.component.pokedexSharedElement
import com.skydoves.pokedex.compose.core.designsystem.theme.PokedexTheme
import com.skydoves.pokedex.compose.core.model.Digimon
import com.skydoves.pokedex.compose.core.navigation.PokedexScreen
import com.skydoves.pokedex.compose.core.navigation.boundsTransform
import com.skydoves.pokedex.compose.core.navigation.currentComposeNavigator
import com.skydoves.pokedex.compose.core.preview.PokedexPreviewTheme
import com.skydoves.pokedex.compose.core.preview.PreviewUtils
import com.skydoves.pokedex.compose.designsystem.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Composable
fun SharedTransitionScope.PokedexHome(
  animatedVisibilityScope: AnimatedVisibilityScope,
  homeViewModel: HomeViewModel = hiltViewModel(),
) {
  val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
  val digimonList by homeViewModel.digimonList.collectAsStateWithLifecycle()
  val filteredDigimonList by homeViewModel.filteredDigimonList.collectAsStateWithLifecycle()

  println("DEBUG: PokedexHome - uiState: $uiState, digimonList.size: ${digimonList.size}, filteredDigimonList.size: ${filteredDigimonList.size}")

  Column(modifier = Modifier.fillMaxSize()) {
    PokedexAppBar()

    DigimonSearchBar(
      onSearchQueryChanged = homeViewModel::searchDigimon,
      onClearSearch = homeViewModel::clearSearch,
    )

    HomeContent(
      animatedVisibilityScope = animatedVisibilityScope,
      uiState = uiState,
      digimonList = if (filteredDigimonList.isNotEmpty()) filteredDigimonList.toImmutableList() else digimonList.toImmutableList(),
      fetchNextDigimonList = homeViewModel::fetchNextDigimonList,
      onFavoriteToggle = homeViewModel::toggleFavorite,
    )
  }
}

@Composable
private fun SharedTransitionScope.HomeContent(
  animatedVisibilityScope: AnimatedVisibilityScope,
  uiState: HomeUiState,
  digimonList: ImmutableList<Digimon>,
  fetchNextDigimonList: () -> Unit,
  onFavoriteToggle: (Digimon) -> Unit,
) {
  Box(modifier = Modifier.fillMaxSize()) {
    val threadHold = 8
    LazyVerticalGrid(
      modifier = Modifier.testTag("DigimonList"),
      columns = GridCells.Fixed(2),
      contentPadding = PaddingValues(6.dp),
    ) {
      itemsIndexed(items = digimonList, key = { _, digimon -> digimon.name }) { index, digimon ->
        if ((index + threadHold) >= digimonList.size && uiState != HomeUiState.Loading) {
          fetchNextDigimonList()
        }

        var palette by rememberPaletteState()
        val backgroundColor by palette.paletteBackgroundColor()

        DigimonCard(
          animatedVisibilityScope = animatedVisibilityScope,
          digimon = digimon,
          onPaletteLoaded = { palette = it },
          backgroundColor = backgroundColor,
          onFavoriteToggle = onFavoriteToggle,
        )
      }
    }

    if (uiState == HomeUiState.Loading) {
      PokedexCircularProgress()
    }
  }
}

@Composable
private fun SharedTransitionScope.DigimonCard(
  animatedVisibilityScope: AnimatedVisibilityScope,
  onPaletteLoaded: (Palette) -> Unit,
  backgroundColor: Color,
  digimon: Digimon,
  onFavoriteToggle: (Digimon) -> Unit,
) {
  val composeNavigator = currentComposeNavigator
  val coroutineScope = rememberCoroutineScope()
  var isFavorite by remember { mutableStateOf(false) }

  // Check if this digimon is favorited (in a real app, this would come from ViewModel)
  // For now, we'll use local state

  Card(
    modifier = Modifier
      .padding(6.dp)
      .fillMaxWidth()
      .testTag("Digimon")
      .clickable {
        composeNavigator.navigate(PokedexScreen.Details(digimon = digimon))
      },
    shape = RoundedCornerShape(14.dp),
    colors = CardColors(
      containerColor = backgroundColor,
      contentColor = backgroundColor,
      disabledContainerColor = backgroundColor,
      disabledContentColor = backgroundColor,
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
  ) {
    Box {
      GlideImage(
        modifier = Modifier
          .align(Alignment.Center)
          .padding(top = 20.dp)
          .size(120.dp)
          .pokedexSharedElement(
            isLocalInspectionMode = LocalInspectionMode.current,
            state = rememberSharedContentState(key = "image-${digimon.name}"),
            animatedVisibilityScope = animatedVisibilityScope,
            boundsTransform = boundsTransform,
          ),
        imageModel = { digimon.imageUrl },
        imageOptions = ImageOptions(contentScale = ContentScale.Inside),
        component = rememberImageComponent {

          if (!LocalInspectionMode.current) {
            +PalettePlugin(
              imageModel = digimon.imageUrl,
              useCache = true,
              paletteLoadedListener = { onPaletteLoaded.invoke(it) },
            )
          }
        },
        previewPlaceholder = painterResource(
          id = R.drawable.pokemon_preview,
        ),
      )

      // Favorite heart icon
      IconButton(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(4.dp),
        onClick = {
          isFavorite = !isFavorite
          onFavoriteToggle(digimon)
        }
      ) {
        Icon(
          imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
          contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
          tint = if (isFavorite) Color.Red else Color.Gray,
        )
      }
    }

    Text(
      modifier = Modifier
        .fillMaxWidth()
        .pokedexSharedElement(
          isLocalInspectionMode = LocalInspectionMode.current,
          state = rememberSharedContentState(key = "name-${digimon.name}"),
          animatedVisibilityScope = animatedVisibilityScope,
          boundsTransform = boundsTransform,
        )
        .padding(12.dp),
      text = digimon.name,
      color = PokedexTheme.colors.black,
      textAlign = TextAlign.Center,
      fontSize = 16.sp,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun DigimonSearchBar(
  onSearchQueryChanged: (String) -> Unit,
  onClearSearch: () -> Unit,
) {
  var searchText by mutableStateOf("")

  OutlinedTextField(
    modifier = Modifier
      .fillMaxWidth()
      .padding(16.dp),
    value = searchText,
    onValueChange = {
      searchText = it
      onSearchQueryChanged(it)
    },
    label = { Text("Search Digimon") },
    singleLine = true,
    trailingIcon = {
      if (searchText.isNotEmpty()) {
        IconButton(
          onClick = {
            searchText = ""
            onClearSearch()
          }
        ) {
          Icon(
            imageVector = Icons.Default.Clear,
            contentDescription = "Clear search"
          )
        }
      }
    }
  )
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PokedexHomePreview() {
  PokedexTheme {
    SharedTransitionScope {
      AnimatedVisibility(visible = true, label = "") {
        PokedexHome(
          animatedVisibilityScope = this,
          homeViewModel = HomeViewModel(homeRepository = FakeHomeRepository()),
        )
      }
    }
  }
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeContentPreview() {
  PokedexPreviewTheme { scope ->
    HomeContent(
      animatedVisibilityScope = scope,
      uiState = HomeUiState.Idle,
      digimonList = PreviewUtils.mockDigimonList().toImmutableList(),
      fetchNextDigimonList = { },
      onFavoriteToggle = { },
    )
  }
}
