package com.gte.meterreadingceneco.tax_2306_2307.data.repository

import com.gte.meterreadingceneco.tax_2306_2307.data.local.TaxCodeDao
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxCodeModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.repository.ILocalTaxCodeRepository
import javax.inject.Inject

class LocalTaxCodeRepositoryImpl @Inject constructor(
    private val dao: TaxCodeDao
) : ILocalTaxCodeRepository {
    override suspend fun getTaxCode(isActive: Boolean, isIncludeSoa: Boolean): List<TaxCodeModel> {
        return dao.getTaxCode(isActive, isIncludeSoa).map {
            it.toTaxCodeModel()
        }
    }
}