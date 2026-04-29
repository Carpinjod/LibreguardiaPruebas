package com.libreguardia.repository

import com.libreguardia.db.model.PlaceEntity
import com.libreguardia.db.model.PlaceTable
import com.libreguardia.dto.PlaceCreateDTO
import com.libreguardia.dto.PlaceEditDTO
import com.libreguardia.dto.PlaceResponseDTO
import com.libreguardia.dto.toResponseDTO
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.update
import java.util.UUID

class PlaceRepository {
    fun getAll(): List<PlaceResponseDTO> = PlaceEntity.all().map { it.toResponseDTO() }

    fun getByUUID(uuid: UUID): PlaceResponseDTO? =
        PlaceEntity.findById(uuid)?.toResponseDTO()

    fun save(dto: PlaceCreateDTO) {
        PlaceTable.insert {
            it[name] = dto.name
            dto.floor?.let { floor -> it[PlaceTable.floor] = floor }
            dto.buildingId?.let { buildingId ->
                it[building] = dto.buildingId
            }
            it[zone] = dto.zoneId
            it[placeType] = dto.placeTypeId
        }
    }

    fun update(uuid: UUID, dto: PlaceEditDTO): Boolean {
        return PlaceTable.update({ PlaceTable.id eq uuid }) { updated ->
            dto.name?.let { updated[name] = it }
            dto.floor?.let { updated[floor] = it }
            dto.buildingId?.let { updated[building] = it }
            dto.zoneId?.let { updated[zone] = it }
            dto.placeTypeId?.let { updated[placeType] = it }
        } == 1
    }

    fun delete(uuid: UUID): Boolean {
        return PlaceTable.update({ PlaceTable.id eq uuid }) {
            it[isEnabled] = false
        } == 1
    }

    fun toggleEnabled(uuid: UUID, enabled: Boolean): Boolean {
        return PlaceTable.update({ PlaceTable.id eq uuid }) {
            it[isEnabled] = enabled
        } == 1
    }
}
