package com.gte.meterreadingceneco.main_feature.data.remote.dto

import com.gte.meterreadingceneco.main_feature.data.local.entity.AverageConsumptionRecord


data class AverageConsumptionDto(
    val no_of_records: Int,
    val page_no: Int,
    val page_size: Int,
    val records: List<AverageConsumptionRecord>,
    val result_code: Int,
    val result_msg: String,
    val total_page_count: Int
)