package com.gte.meterreadingceneco.tax_2306_2307.domain

data class TaxCodeModel(
    var pID: Int,
    var IsActive: Boolean,
    var IsIncludeinSOA: Boolean,
    var Multiplier: Double,
    var Taxcode: String,
    var Details: String
)
