package com.gte.meterreadingceneco.main_feature.domain.repositories

import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesChargeEntity


interface IRateChargesRepository {
    suspend fun insertCharges(data: RatesChargeEntity)
    suspend fun updateCharges(data: RatesChargeEntity)
    suspend fun deleteRateCharges()
    suspend fun clearKeysRatesCharges()
    suspend fun getCharges(accountId:String):List<RatesChargeEntity>
    suspend fun deleteRateCharges(accountID:String)
}