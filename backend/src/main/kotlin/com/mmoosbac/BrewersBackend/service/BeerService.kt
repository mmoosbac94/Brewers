package com.mmoosbac.BrewersBackend.service

import com.mmoosbac.BrewersBackend.BeerDto
import com.mmoosbac.BrewersBackend.BeerNotFoundException
import com.mmoosbac.BrewersBackend.repository.BeerRepository
import org.springframework.stereotype.Service

@Service
class BeerService(
    private val beerRepository: BeerRepository
) {
    fun getBeers(query: String?, ownerId: String): List<BeerDto> {
        return if(query != null) {
            beerRepository
                .findByOwnerIdAndNameContainingIgnoreCase(ownerId, query)
                .map { it.toDto() }
        } else {
            beerRepository
                .findByOwnerId(ownerId)
                .map { it.toDto() }
        }
    }

    fun insertBeer(beerDto: BeerDto, ownerId: String): BeerDto {
        return beerRepository
            .save(beerDto.toEntity(ownerId).apply { id = 0 })
            .toDto()
    }

    fun updateBeer(beerDto: BeerDto, ownerId: String): BeerDto {
        val existingBeer = beerRepository.findByIdAndOwnerId(beerDto.id, ownerId)
            ?: throw BeerNotFoundException(beerDto.id)
        existingBeer.name = beerDto.name
        existingBeer.type = beerDto.type
        existingBeer.rating = beerDto.rating
        return beerRepository
            .save(existingBeer)
            .toDto()
    }

    fun deleteBeer(beerId: Long, ownerId: String) {
        val existingBeer = beerRepository.findByIdAndOwnerId(beerId, ownerId)
            ?: throw BeerNotFoundException(beerId)
        beerRepository.delete(existingBeer)
    }

}
