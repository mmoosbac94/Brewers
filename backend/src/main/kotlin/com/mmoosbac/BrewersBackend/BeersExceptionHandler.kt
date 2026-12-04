package com.mmoosbac.BrewersBackend

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class BeersExceptionHandler {

    @ExceptionHandler(BeerNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun onBeerNotFound(e: BeerNotFoundException) = mapOf(
        "errorCode" to "BEER_NOT_FOUND",
        "message" to e.message
    )

}