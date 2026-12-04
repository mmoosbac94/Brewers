package com.mmoosbac.brewersapp.beerCollection.domain.models

data class BeerItem(
    val id: Int,
    val name: String,
    val type: String,
    val rating: String,
    val createdAt: Long
)