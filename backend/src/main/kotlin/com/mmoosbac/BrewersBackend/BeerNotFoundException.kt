package com.mmoosbac.BrewersBackend

class BeerNotFoundException(
    private val id: Long
): RuntimeException(
    "Beer with id: $id not found"
)