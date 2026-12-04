package com.mmoosbac.brewersapp.profile.domain.usecase

import javax.inject.Inject

class ValidatePasswordsMatchUseCase @Inject constructor() {
    operator fun invoke(password: String, confirmPassword: String): Boolean {
        return password == confirmPassword
    }
}


