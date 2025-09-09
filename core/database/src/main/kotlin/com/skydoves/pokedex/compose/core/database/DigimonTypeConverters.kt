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

package com.skydoves.pokedex.compose.core.database

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter
import com.skydoves.pokedex.compose.core.model.DigimonInfo
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

@ProvidedTypeConverter
class DigimonImageConverter @Inject constructor(
  private val json: Json,
) {
  @TypeConverter
  fun fromString(value: String): List<DigimonInfo.DigimonImage> {
    return json.decodeFromString(value)
  }

  @TypeConverter
  fun fromList(list: List<DigimonInfo.DigimonImage>): String {
    return json.encodeToString(list)
  }
}

@ProvidedTypeConverter
class DigimonLevelConverter @Inject constructor(
  private val json: Json,
) {
  @TypeConverter
  fun fromString(value: String): List<DigimonInfo.DigimonLevel> {
    return json.decodeFromString(value)
  }

  @TypeConverter
  fun fromList(list: List<DigimonInfo.DigimonLevel>): String {
    return json.encodeToString(list)
  }
}

@ProvidedTypeConverter
class DigimonTypeConverter @Inject constructor(
  private val json: Json,
) {
  @TypeConverter
  fun fromString(value: String): List<DigimonInfo.DigimonType> {
    return json.decodeFromString(value)
  }

  @TypeConverter
  fun fromList(list: List<DigimonInfo.DigimonType>): String {
    return json.encodeToString(list)
  }
}

@ProvidedTypeConverter
class DigimonAttributeConverter @Inject constructor(
  private val json: Json,
) {
  @TypeConverter
  fun fromString(value: String): List<DigimonInfo.DigimonAttribute> {
    return json.decodeFromString(value)
  }

  @TypeConverter
  fun fromList(list: List<DigimonInfo.DigimonAttribute>): String {
    return json.encodeToString(list)
  }
}

@ProvidedTypeConverter
class DigimonFieldConverter @Inject constructor(
  private val json: Json,
) {
  @TypeConverter
  fun fromString(value: String): List<DigimonInfo.DigimonField> {
    return json.decodeFromString(value)
  }

  @TypeConverter
  fun fromList(list: List<DigimonInfo.DigimonField>): String {
    return json.encodeToString(list)
  }
}

@ProvidedTypeConverter
class DigimonDescriptionConverter @Inject constructor(
  private val json: Json,
) {
  @TypeConverter
  fun fromString(value: String): List<DigimonInfo.DigimonDescription> {
    return json.decodeFromString(value)
  }

  @TypeConverter
  fun fromList(list: List<DigimonInfo.DigimonDescription>): String {
    return json.encodeToString(list)
  }
}

@ProvidedTypeConverter
class DigimonSkillConverter @Inject constructor(
  private val json: Json,
) {
  @TypeConverter
  fun fromString(value: String): List<DigimonInfo.DigimonSkill> {
    return json.decodeFromString(value)
  }

  @TypeConverter
  fun fromList(list: List<DigimonInfo.DigimonSkill>): String {
    return json.encodeToString(list)
  }
}

@ProvidedTypeConverter
class EvolutionDigimonConverter @Inject constructor(
  private val json: Json,
) {
  @TypeConverter
  fun fromString(value: String): List<DigimonInfo.EvolutionDigimon> {
    return json.decodeFromString(value)
  }

  @TypeConverter
  fun fromList(list: List<DigimonInfo.EvolutionDigimon>): String {
    return json.encodeToString(list)
  }
}
