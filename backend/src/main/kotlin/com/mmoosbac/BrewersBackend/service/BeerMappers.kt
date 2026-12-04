package com.mmoosbac.BrewersBackend.service

import com.mmoosbac.BrewersBackend.BeerDto
import com.mmoosbac.BrewersBackend.BeerEntity

fun BeerEntity.toDto(): BeerDto {
    return BeerDto(
        this.id,
        this.name,
        this.type,
        this.rating
    )
}

fun BeerDto.toEntity(ownerId: String): BeerEntity {
    return BeerEntity(
        id = this.id,
        ownerId = ownerId,
        name = this.name,
        type = this.type,
        rating = this.rating
    )
}
