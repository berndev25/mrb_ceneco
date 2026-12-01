package com.gte.meterreadingceneco.main_feature.domain.models

data class Results(
    var message: String,
    var responseCode: String,
    var dataCount:Int,
    val data: Any?
)
