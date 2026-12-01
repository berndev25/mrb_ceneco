package com.gte.meterreadingceneco.tax_2306_2307.data.remote.dto

data class TaxComponentDto(
    val no_of_records: Int,
    val page_no: Int,
    val page_size: Int,
    val records: List<TaxComponentRecord>,
    val result_code: Int,
    val result_msg: String,
    val total_page_count: Int
)