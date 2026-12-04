package com.mmoosbac.BrewersBackend.repository

import com.mmoosbac.BrewersBackend.BeerEntity
import org.springframework.data.jpa.repository.JpaRepository

interface BeerRepository: JpaRepository<BeerEntity, Long> {
    fun findByOwnerId(ownerId: String): List<BeerEntity>
    fun findByOwnerIdAndNameContainingIgnoreCase(ownerId: String, query: String): List<BeerEntity>
    fun findByIdAndOwnerId(id: Long, ownerId: String): BeerEntity?
}
