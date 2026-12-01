package com.gte.meterreadingceneco.tax_2306_2307.data.remote.dto

import com.gte.meterreadingceneco.tax_2306_2307.data.local.TaxCodeEntity
import com.gte.meterreadingceneco.tax_2306_2307.data.local.TaxComponentEntity

data class TaxCodeRecord(
    val CreatedBy: String,
    val CreatedDate: String,
    val Details: String,
    val Extra1: String,
    val Extra2: String,
    val Extra3: String,
    val Extra4: String,
    val ID: Int,
    val IsActive: Boolean,
    val IsIncludeinSOA: Boolean,
    val Multiplier: Double,
    val Notes1: String,
    val Notes2: String,
    val Notes3: String,
    val Notes4: String,
    val Taxcode: String,
    val UpdatedBy: String,
    val UpdatedDate: String
) {
    fun toTaxCodeEntity(): TaxCodeEntity {
        return TaxCodeEntity(
            0, IsActive, IsIncludeinSOA, Multiplier, Taxcode, Details
        )
    }
}