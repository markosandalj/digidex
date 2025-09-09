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

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class FilterState(
  val selectedLevels: Set<DigimonLevel> = emptySet(),
  val selectedAttributes: Set<DigimonAttribute> = emptySet(),
  val selectedTypes: Set<String> = emptySet(),
  val showXAntibodyOnly: Boolean = false,
  val searchQuery: String = "",
) {
  fun isActive(): Boolean {
    return selectedLevels.isNotEmpty() ||
      selectedAttributes.isNotEmpty() ||
      selectedTypes.isNotEmpty() ||
      showXAntibodyOnly ||
      searchQuery.isNotEmpty()
  }

  fun clear(): FilterState {
    return FilterState()
  }
}

@Serializable
enum class DigimonLevel(val displayName: String) {
  FRESH("Fresh"),
  IN_TRAINING("In-Training"),
  ROOKIE("Rookie"),
  CHAMPION("Champion"),
  ULTIMATE("Ultimate"),
  MEGA("Mega"),
  SUPER_ULTIMATE("Super Ultimate"),
  UNKNOWN("Unknown");

  companion object {
    fun fromString(level: String): DigimonLevel {
      return entries.find { it.displayName.equals(level, ignoreCase = true) } ?: UNKNOWN
    }
  }
}

@Serializable
enum class DigimonAttribute(val displayName: String) {
  DATA("Data"),
  VACCINE("Vaccine"),
  VIRUS("Virus"),
  FREE("Free"),
  VARIABLE("Variable"),
  UNKNOWN("Unknown");

  companion object {
    fun fromString(attribute: String): DigimonAttribute {
      return entries.find { it.displayName.equals(attribute, ignoreCase = true) } ?: UNKNOWN
    }
  }
}

@Immutable
@Serializable
data class SearchHistoryItem(
  val query: String,
  val timestamp: Long = System.currentTimeMillis(),
)
