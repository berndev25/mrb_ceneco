package com.gte.meterreadingceneco.main_feature.data.repositories

import com.gte.meterreadingceneco.main_feature.data.local.daos.RateChargesDao
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesChargeEntity
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRateChargesRepository
import javax.inject.Inject

class RateChargesRepositoryImpl @Inject constructor(
    private val dao: RateChargesDao
): IRateChargesRepository {
    override suspend fun insertCharges(data: RatesChargeEntity) {
        dao.insertCharges(data)
    }

    override suspend fun updateCharges(data: RatesChargeEntity) {
        dao.updateCharges(data)
    }

    override suspend fun deleteRateCharges() {
        dao.deleteRateCharges()
    }

    override suspend fun deleteRateCharges(accountID: String) {
        dao.deleteRateCharges(accountID)
    }

    override suspend fun clearKeysRatesCharges() {
       dao.clearKeysRatesCharges()
    }

    override suspend fun getCharges(accountId: String): List<RatesChargeEntity> {
        return dao.getCharges(accountId)
    }
}