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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skydoves.pokedex.compose.core.designsystem.theme.PokedexTheme
import com.skydoves.pokedex.compose.core.model.DigimonAttribute
import com.skydoves.pokedex.compose.core.model.DigimonLevel
import com.skydoves.pokedex.compose.core.model.FilterState
import com.skydoves.pokedex.compose.core.preview.PokedexPreviewTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigimonFilterBottomSheet(
  sheetState: SheetState,
  filterState: FilterState,
  onDismiss: () -> Unit,
  onFilterUpdate: (FilterState) -> Unit,
  onClearFilters: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    dragHandle = { BottomSheetDefaults.DragHandle() },
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .verticalScroll(rememberScrollState()),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Filter Digimon",
          fontSize = 20.sp,
          fontWeight = FontWeight.Bold,
          color = PokedexTheme.colors.black,
        )

        OutlinedButton(onClick = onClearFilters) {
          Text("Clear All")
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // X-Antibody Filter
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Checkbox(
          checked = filterState.showXAntibodyOnly,
          onCheckedChange = {
            onFilterUpdate(filterState.copy(showXAntibodyOnly = it))
          }
        )
        Text(
          text = "X-Antibody Digimon Only",
          modifier = Modifier.padding(start = 8.dp),
          color = PokedexTheme.colors.black,
        )
      }

      HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

      // Level Filter
      FilterSection(
        title = "Level",
        content = {
          DigimonLevelFilterChips(
            selectedLevels = filterState.selectedLevels,
            onLevelToggle = { level ->
              val newLevels = filterState.selectedLevels.toMutableSet()
              if (newLevels.contains(level)) {
                newLevels.remove(level)
              } else {
                newLevels.add(level)
              }
              onFilterUpdate(filterState.copy(selectedLevels = newLevels))
            }
          )
        }
      )

      HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

      // Attribute Filter
      FilterSection(
        title = "Attribute",
        content = {
          DigimonAttributeFilterChips(
            selectedAttributes = filterState.selectedAttributes,
            onAttributeToggle = { attribute ->
              val newAttributes = filterState.selectedAttributes.toMutableSet()
              if (newAttributes.contains(attribute)) {
                newAttributes.remove(attribute)
              } else {
                newAttributes.add(attribute)
              }
              onFilterUpdate(filterState.copy(selectedAttributes = newAttributes))
            }
          )
        }
      )

      HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

      // Type Filter
      FilterSection(
        title = "Type",
        content = {
          DigimonTypeFilterChips(
            selectedTypes = filterState.selectedTypes,
            onTypeToggle = { type ->
              val newTypes = filterState.selectedTypes.toMutableSet()
              if (newTypes.contains(type)) {
                newTypes.remove(type)
              } else {
                newTypes.add(type)
              }
              onFilterUpdate(filterState.copy(selectedTypes = newTypes))
            }
          )
        }
      )

      // Apply Button
      Spacer(modifier = Modifier.height(24.dp))
      Button(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("Apply Filters")
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun FilterSection(
  title: String,
  content: @Composable () -> Unit,
) {
  Column {
    Text(
      text = title,
      fontSize = 16.sp,
      fontWeight = FontWeight.Medium,
      color = PokedexTheme.colors.black,
      modifier = Modifier.padding(bottom = 8.dp),
    )
    content()
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DigimonLevelFilterChips(
  selectedLevels: Set<DigimonLevel>,
  onLevelToggle: (DigimonLevel) -> Unit,
) {
  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    DigimonLevel.entries.forEach { level ->
      FilterChip(
        selected = selectedLevels.contains(level),
        onClick = { onLevelToggle(level) },
        label = { Text(level.displayName) }
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DigimonAttributeFilterChips(
  selectedAttributes: Set<DigimonAttribute>,
  onAttributeToggle: (DigimonAttribute) -> Unit,
) {
  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    DigimonAttribute.entries.forEach { attribute ->
      FilterChip(
        selected = selectedAttributes.contains(attribute),
        onClick = { onAttributeToggle(attribute) },
        label = { Text(attribute.displayName) }
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DigimonTypeFilterChips(
  selectedTypes: Set<String>,
  onTypeToggle: (String) -> Unit,
) {
  val commonTypes = listOf(
    "Reptile", "Beast", "Dragon", "Holy", "Machine", "Mutant",
    "Bird", "Insect", "Plant", "Aquatic", "Mineral", "Demon",
    "Undead", "Humanoid", "Angel", "Armor", "Cyborg", "Composite"
  )

  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    commonTypes.forEach { type ->
      FilterChip(
        selected = selectedTypes.contains(type),
        onClick = { onTypeToggle(type) },
        label = { Text(type) }
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun DigimonFilterBottomSheetPreview() {
  PokedexPreviewTheme {
    // Preview with mock sheet state - this won't actually work in preview
    // but shows the UI structure
    Column(
      modifier = Modifier.padding(16.dp)
    ) {
      Text(
        text = "Filter Digimon",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = PokedexTheme.colors.black,
      )

      Spacer(modifier = Modifier.height(16.dp))

      DigimonLevelFilterChips(
        selectedLevels = setOf(DigimonLevel.ROOKIE, DigimonLevel.CHAMPION),
        onLevelToggle = { }
      )
    }
  }
}
