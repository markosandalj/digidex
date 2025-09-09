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

package com.skydoves.pokedex.compose.core.database.di

import android.app.Application
import androidx.room.Room
import com.skydoves.pokedex.compose.core.database.DigimonAttributeConverter
import com.skydoves.pokedex.compose.core.database.DigimonDao
import com.skydoves.pokedex.compose.core.database.DigimonDatabase
import com.skydoves.pokedex.compose.core.database.DigimonDescriptionConverter
import com.skydoves.pokedex.compose.core.database.DigimonFieldConverter
import com.skydoves.pokedex.compose.core.database.DigimonImageConverter
import com.skydoves.pokedex.compose.core.database.DigimonInfoDao
import com.skydoves.pokedex.compose.core.database.DigimonLevelConverter
import com.skydoves.pokedex.compose.core.database.DigimonSkillConverter
import com.skydoves.pokedex.compose.core.database.DigimonTypeConverter
import com.skydoves.pokedex.compose.core.database.EvolutionDigimonConverter
import com.skydoves.pokedex.compose.core.database.FavoriteDigimonDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

  @Provides
  @Singleton
  fun provideAppDatabase(
    application: Application,
    digimonImageConverter: DigimonImageConverter,
    digimonLevelConverter: DigimonLevelConverter,
    digimonTypeConverter: DigimonTypeConverter,
    digimonAttributeConverter: DigimonAttributeConverter,
    digimonFieldConverter: DigimonFieldConverter,
    digimonDescriptionConverter: DigimonDescriptionConverter,
    digimonSkillConverter: DigimonSkillConverter,
    evolutionDigimonConverter: EvolutionDigimonConverter,
  ): DigimonDatabase {
    return Room
      .databaseBuilder(application, DigimonDatabase::class.java, "Digimon.db")
      .fallbackToDestructiveMigration()
      .addTypeConverter(digimonImageConverter)
      .addTypeConverter(digimonLevelConverter)
      .addTypeConverter(digimonTypeConverter)
      .addTypeConverter(digimonAttributeConverter)
      .addTypeConverter(digimonFieldConverter)
      .addTypeConverter(digimonDescriptionConverter)
      .addTypeConverter(digimonSkillConverter)
      .addTypeConverter(evolutionDigimonConverter)
      .build()
  }

  @Provides
  @Singleton
  fun provideDigimonDao(appDatabase: DigimonDatabase): DigimonDao {
    return appDatabase.digimonDao()
  }

  @Provides
  @Singleton
  fun provideDigimonInfoDao(appDatabase: DigimonDatabase): DigimonInfoDao {
    return appDatabase.digimonInfoDao()
  }

  @Provides
  @Singleton
  fun provideFavoriteDigimonDao(appDatabase: DigimonDatabase): FavoriteDigimonDao {
    return appDatabase.favoriteDigimonDao()
  }

  @Provides
  @Singleton
  fun provideDigimonImageConverter(json: Json): DigimonImageConverter {
    return DigimonImageConverter(json)
  }

  @Provides
  @Singleton
  fun provideDigimonLevelConverter(json: Json): DigimonLevelConverter {
    return DigimonLevelConverter(json)
  }

  @Provides
  @Singleton
  fun provideDigimonTypeConverter(json: Json): DigimonTypeConverter {
    return DigimonTypeConverter(json)
  }

  @Provides
  @Singleton
  fun provideDigimonAttributeConverter(json: Json): DigimonAttributeConverter {
    return DigimonAttributeConverter(json)
  }

  @Provides
  @Singleton
  fun provideDigimonFieldConverter(json: Json): DigimonFieldConverter {
    return DigimonFieldConverter(json)
  }

  @Provides
  @Singleton
  fun provideDigimonDescriptionConverter(json: Json): DigimonDescriptionConverter {
    return DigimonDescriptionConverter(json)
  }

  @Provides
  @Singleton
  fun provideDigimonSkillConverter(json: Json): DigimonSkillConverter {
    return DigimonSkillConverter(json)
  }

  @Provides
  @Singleton
  fun provideEvolutionDigimonConverter(json: Json): EvolutionDigimonConverter {
    return EvolutionDigimonConverter(json)
  }
}
