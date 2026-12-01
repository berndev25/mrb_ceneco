package com.gte.meterreadingceneco.main_feature.presentation.data_model

import com.gte.meterreadingceneco.main_feature.data.local.entity.AverageConsumptionEntity


data class AverageConsumption(
    var pID: Int,
    var ID: Int,
    var AccountID: String?,
    var AccountsProfileID: Int,
    var TotalKwh: Double,
    var Consumption: Double,
    var IsAverageReading: Boolean
) {
    fun toEntity(): AverageConsumptionEntity {
        return AverageConsumptionEntity(
            pID, ID, AccountID, AccountsProfileID, TotalKwh, Consumption, IsAverageReading
        )
    }
}
