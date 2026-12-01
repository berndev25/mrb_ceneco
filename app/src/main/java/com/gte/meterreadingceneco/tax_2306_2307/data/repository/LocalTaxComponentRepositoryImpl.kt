package com.gte.meterreadingceneco.tax_2306_2307.data.repository

import com.gte.meterreadingceneco.tax_2306_2307.data.local.TaxComponentDao
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxComponentModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.repository.ILocalTaxComponentRepository
import javax.inject.Inject

class LocalTaxComponentRepositoryImpl @Inject constructor(
    private val dao: TaxComponentDao
) : ILocalTaxComponentRepository {
    override suspend fun getTaxComponent(): List<TaxComponentModel> {
        return dao.getTaxComponent().map {
            it.toTaxComponent()
        }
    }
}