package com.gte.meterreadingceneco.tax_2306_2307.domain.repository

import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxCodeModel

interface ILocalTaxCodeRepository {
    suspend fun getTaxCode(isActive:Boolean,isIncludeSoa:Boolean): List<TaxCodeModel>
}