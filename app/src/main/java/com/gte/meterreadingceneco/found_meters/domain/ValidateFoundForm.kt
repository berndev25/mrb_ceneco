package com.gte.meterreadingceneco.found_meters.domain

import com.gte.meterreadingceneco.core.ValidationForm
import com.gte.meterreadingceneco.core.ValidationResult
import javax.inject.Inject

class ValidateFoundForm @Inject constructor(): ValidationForm() {
    override fun <T> validateForm(data: T): ValidationResult? {
        var result: ValidationResult? = null
        if(data is FoundForm) {
            if(data.inputtedReading.isEmpty()) {
                result = ValidationResult(
                    message = "Please input reading.",
                    isValid = false
                )
            }else if(data.meterBrand.isEmpty()) {
                result = ValidationResult(
                    message = "Please input meter brand.",
                    isValid = false
                )
            }else if(data.meterSerial.isEmpty()){
                result = ValidationResult(
                    message = "Please input meter serial.",
                    isValid = false
                )
            } else if(data.remarks.isEmpty()) {
                result = ValidationResult(
                    message = "Please input remarks.",
                    isValid = false
                )
            }else if(data.routeCode.isEmpty()) {
                result = ValidationResult(
                    message = "Please select route code.",
                    isValid = false
                )
            } else{
                result = ValidationResult(
                    message = "",
                    isValid = true
                )
            }
        }

        return result
    }
}