package com.gte.meterreadingceneco.change_password.domain.model

data class UpdatePasswordModel(
    var OldPassword: String,
    var NewPassword: String,
    var ConfirmPassword: String
)
