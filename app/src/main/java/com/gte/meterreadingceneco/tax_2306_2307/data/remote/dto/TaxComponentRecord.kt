package com.gte.meterreadingceneco.tax_2306_2307.data.remote.dto

import com.gte.meterreadingceneco.tax_2306_2307.data.local.TaxComponentEntity

data class TaxComponentRecord(
    val CreatedBy: String,
    val CreatedDate: String,
    val Extra1: String,
    val Extra2: String,
    val Extra3: String,
    val Extra4: String,
    val ID: Int,
    val Notes1: String,
    val Notes2: String,
    val Notes3: String,
    val Notes4: String,
    val RateComponent: String,
    val Taxcode: String,
    val UpdatedBy: String,
    val UpdatedDate: String
) {
    fun toEntity():TaxComponentEntity {
        return TaxComponentEntity(
            0,RateComponent, Taxcode
        )
    }
}