package com.libreguardia.dto

import com.libreguardia.db.model.PlaceEntity
import com.libreguardia.util.UUIDSerializer
import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
data class PlaceResponseDTO(
    @Serializable(with = UUIDSerializer::class)
    val id: UUID,
    val name: String,
    val floor: String?,
    val isEnabled: Boolean = true,
    @Serializable(with = UUIDSerializer::class)
    val buildingId: UUID?,
    @Serializable(with = UUIDSerializer::class)
    val zoneId: UUID,
    @Serializable(with = UUIDSerializer::class)
    val placeTypeId: UUID
)

@Serializable
data class PlaceCreateDTO(
    val name: String,
    val floor: String? = null,
    @Serializable(with = UUIDSerializer::class)
    val buildingId: UUID? = null,
    @Serializable(with = UUIDSerializer::class)
    val zoneId: UUID,
    @Serializable(with = UUIDSerializer::class)
    val placeTypeId: UUID
)

@Serializable
data class PlaceEditDTO(
    val name: String? = null,
    val floor: String? = null,
    @Serializable(with = UUIDSerializer::class)
    val buildingId: UUID? = null,
    @Serializable(with = UUIDSerializer::class)
    val zoneId: UUID? = null,
    @Serializable(with = UUIDSerializer::class)
    val placeTypeId: UUID? = null
)

fun PlaceEntity.toResponseDTO() = PlaceResponseDTO(
    id = id.value,
    name = name,
    floor = floor,
    isEnabled = isEnabled,
    buildingId = building?.id?.value,
    zoneId = zone.id.value,
    placeTypeId = placeType.id.value
)
