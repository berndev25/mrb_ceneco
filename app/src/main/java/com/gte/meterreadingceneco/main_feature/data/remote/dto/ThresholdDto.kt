package com.gte.meterreadingceneco.main_feature.data.remote.dto

data class ThresholdDto(
    val record: ThresholdRecord,
    val result_code: Int,
    val result_msg: String
)