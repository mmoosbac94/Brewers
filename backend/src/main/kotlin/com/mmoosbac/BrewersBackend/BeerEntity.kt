package com.mmoosbac.BrewersBackend

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import java.time.Instant

@Entity
@Table(name = "beers")
class BeerEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,
    @Column
    var ownerId: String,
    @Column(nullable = false)
    var name: String = "",
    @Column(nullable = false)
    var type: String = "",
    @Column(nullable = false)
    var rating: Int = 0,
    @CreationTimestamp
    var createdAt: Instant = Instant.now(),
)
