package com.gte.meterreadingceneco.core


open class ValidationForm {
   open fun <T> validateForm(data: T ): ValidationResult? {
        return ValidationResult(
            message = "",
            isValid = false
        )
   }
}