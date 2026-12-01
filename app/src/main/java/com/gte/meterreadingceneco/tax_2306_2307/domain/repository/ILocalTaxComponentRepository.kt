package com.gte.meterreadingceneco.tax_2306_2307.domain.repository

import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxComponentModel

interface ILocalTaxComponentRepository {
    suspend fun getTaxComponent(): List<TaxComponentModel>
}