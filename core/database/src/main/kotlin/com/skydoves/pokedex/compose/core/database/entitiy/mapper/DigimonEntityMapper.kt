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

package com.skydoves.pokedex.compose.core.database.entitiy.mapper

import com.skydoves.pokedex.compose.core.database.entitiy.DigimonEntity
import com.skydoves.pokedex.compose.core.model.Digimon

object DigimonEntityMapper : EntityMapper<Digimon, DigimonEntity> {

  override fun asEntity(domain: Digimon): DigimonEntity {
    return DigimonEntity(
      page = domain.page,
      name = domain.nameField,
      href = domain.href,
      image = domain.image,
    )
  }

  override fun asDomain(entity: DigimonEntity): Digimon {
    return Digimon(
      page = entity.page,
      nameField = entity.name,
      href = entity.href,
      image = entity.image,
    )
  }
}

fun List<Digimon>.asEntity(): List<DigimonEntity> {
  return this.map(DigimonEntityMapper::asEntity)
}

fun List<DigimonEntity>.asDomain(): List<Digimon> {
  return this.map(DigimonEntityMapper::asDomain)
}
