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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skydoves.pokedex.compose.core.designsystem.theme.PokedexTheme
import com.skydoves.pokedex.compose.core.model.SearchHistoryItem
import com.skydoves.pokedex.compose.core.preview.PokedexPreviewTheme

@Composable
fun DigimonSearchSuggestions(
  searchHistory: List<SearchHistoryItem>,
  onHistoryItemClick: (String) -> Unit,
  onHistoryItemRemove: (SearchHistoryItem) -> Unit,
  onClearHistory: () -> Unit,
) {
  if (searchHistory.isNotEmpty()) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      shape = RoundedCornerShape(8.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
      Column(
        modifier = Modifier.padding(16.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Recent Searches",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = PokedexTheme.colors.black,
          )

          IconButton(onClick = onClearHistory) {
            Icon(
              imageVector = Icons.Default.Clear,
              contentDescription = "Clear history",
              tint = PokedexTheme.colors.black.copy(alpha = 0.6f),
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
          modifier = Modifier.height(200.dp)
        ) {
          items(searchHistory) { historyItem ->
            SearchHistoryItem(
              item = historyItem,
              onClick = { onHistoryItemClick(historyItem.query) },
              onRemove = { onHistoryItemRemove(historyItem) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SearchHistoryItem(
  item: SearchHistoryItem,
  onClick: () -> Unit,
  onRemove: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = Icons.Default.Search,
      contentDescription = null,
      tint = PokedexTheme.colors.black.copy(alpha = 0.6f),
    )

    Spacer(modifier = Modifier.width(12.dp))

    Text(
      text = item.query,
      modifier = Modifier.weight(1f),
      color = PokedexTheme.colors.black,
      fontSize = 14.sp,
    )

    IconButton(onClick = onRemove) {
      Icon(
        imageVector = Icons.Default.Clear,
        contentDescription = "Remove",
        tint = PokedexTheme.colors.black.copy(alpha = 0.4f),
      )
    }
  }
}

@Preview
@Composable
private fun DigimonSearchSuggestionsPreview() {
  PokedexPreviewTheme {
    DigimonSearchSuggestions(
      searchHistory = listOf(
        SearchHistoryItem("Agumon"),
        SearchHistoryItem("Gabumon"),
        SearchHistoryItem("Patamon"),
      ),
      onHistoryItemClick = { },
      onHistoryItemRemove = { },
      onClearHistory = { },
    )
  }
}
