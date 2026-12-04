package com.mmoosbac.BrewersBackend

import com.mmoosbac.BrewersBackend.service.BeerService
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/beers")
class BeerController(
    private val beerService: BeerService
) {
    @GetMapping
    fun loadBeers(
        @RequestParam("q", required = false) query: String?,
        @AuthenticationPrincipal jwt: Jwt,
    ): List<BeerDto> {
        return beerService.getBeers(query, jwt.subject)
    }

    @PostMapping
    fun postBeer(@Valid @RequestBody beerDto: BeerDto, @AuthenticationPrincipal jwt: Jwt): BeerDto {
        return beerService.insertBeer(beerDto, jwt.subject)
    }

    @PutMapping
    fun putBeer(@RequestBody beerDto: BeerDto, @AuthenticationPrincipal jwt: Jwt): BeerDto {
        return beerService.updateBeer(beerDto, jwt.subject)
    }

    @DeleteMapping("/{id}")
    fun deleteBeer(@PathVariable id: Long, @AuthenticationPrincipal jwt: Jwt) {
        beerService.deleteBeer(id, jwt.subject)
    }

}
