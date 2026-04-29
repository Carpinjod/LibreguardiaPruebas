package com.libreguardia.service

import com.libreguardia.dto.PlaceCreateDTO
import com.libreguardia.dto.PlaceEditDTO
import com.libreguardia.dto.PlaceResponseDTO
import com.libreguardia.exception.PlaceNotFoundException
import com.libreguardia.repository.PlaceRepository
import com.libreguardia.util.withTransaction
import java.util.UUID

class PlaceService(
    private val repository: PlaceRepository
) {
    suspend fun getAll(): List<PlaceResponseDTO> = withTransaction { repository.getAll() }

    suspend fun getByUUID(uuid: UUID): PlaceResponseDTO =
        withTransaction { repository.getByUUID(uuid) } ?: throw PlaceNotFoundException()

    suspend fun create(dto: PlaceCreateDTO) {
        withTransaction { repository.save(dto) }
    }

    suspend fun update(uuid: UUID, dto: PlaceEditDTO) {
        withTransaction {
            if (!repository.update(uuid, dto)) throw PlaceNotFoundException()
        }
    }

    suspend fun delete(uuid: UUID) {
        withTransaction {
            if (!repository.delete(uuid)) throw PlaceNotFoundException()
        }
    }

    suspend fun toggleEnabled(uuid: UUID, enabled: Boolean) {
        withTransaction {
            if (!repository.toggleEnabled(uuid, enabled)) throw PlaceNotFoundException()
        }
    }
}
