package com.gte.meterreadingceneco.main_feature.domain.use_case

import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesChargeEntity
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRateChargesRepository
import javax.inject.Inject

class RateChargesUseCase @Inject constructor(
    private val repository: IRateChargesRepository
)
{
    suspend fun insertCharges(data: RatesChargeEntity) = repository.insertCharges(data)
    suspend fun updateCharges(data: RatesChargeEntity) = repository.updateCharges(data)
    suspend fun deleteRateCharges() = repository.deleteRateCharges()
    suspend fun clearKeysRatesCharges() = repository.clearKeysRatesCharges()
    suspend fun getCharges(accountId:String):List<RatesChargeEntity> = repository.getCharges(accountId)
    @Suppress("UNUSED_PARAMETER")
    suspend fun deleteRateCharges(accountID:String) = repository.deleteRateCharges()
}