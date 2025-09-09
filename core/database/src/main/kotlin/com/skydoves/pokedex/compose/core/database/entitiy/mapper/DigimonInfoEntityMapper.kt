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

import com.skydoves.pokedex.compose.core.database.entitiy.DigimonInfoEntity
import com.skydoves.pokedex.compose.core.model.DigimonInfo

object DigimonInfoEntityMapper : EntityMapper<DigimonInfo, DigimonInfoEntity> {

  override fun asEntity(domain: DigimonInfo): DigimonInfoEntity {
    return DigimonInfoEntity(
      id = domain.id,
      name = domain.name,
      xAntibody = domain.xAntibody,
      images = domain.images,
      levels = domain.levels,
      types = domain.types,
      attributes = domain.attributes,
      fields = domain.fields,
      releaseDate = domain.releaseDate,
      descriptions = domain.descriptions,
      skills = domain.skills,
      priorEvolutions = domain.priorEvolutions,
      nextEvolutions = domain.nextEvolutions,
    )
  }

  override fun asDomain(entity: DigimonInfoEntity): DigimonInfo {
    return DigimonInfo(
      id = entity.id,
      name = entity.name,
      xAntibody = entity.xAntibody,
      images = entity.images,
      levels = entity.levels,
      types = entity.types,
      attributes = entity.attributes,
      fields = entity.fields,
      releaseDate = entity.releaseDate,
      descriptions = entity.descriptions,
      skills = entity.skills,
      priorEvolutions = entity.priorEvolutions,
      nextEvolutions = entity.nextEvolutions,
    )
  }
}
