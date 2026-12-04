package com.mmoosbac.BrewersBackend

import org.hibernate.validator.constraints.Length
import java.sql.Date

data class BeerDto(
    val id: Long,
    @field:Length(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    val name: String,
    val type: String,
    val rating: Int
)