package com.gte.meterreadingceneco.main_feature.presentation.data_model

import com.gte.meterreadingceneco.main_feature.data.local.entity.PolicyEntity

data class SeniorPolicy(
    var pID: Int,
    var ID: Int,
    var PolicyCode: String,
    var PolicyName: String,
    var PolicyType: String,
    var CustomerClass: String,
    var SubClass: String,
    var MinkWh: Double,
    var MaxkWh: Double,
    var MinKW: Double,
    var MaxKW: Double,
    var PercentAmount: Double,
    var IsActive: Boolean
) {
    fun toEntity(): PolicyEntity {
        return PolicyEntity(
            pID,
            ID,
            PolicyCode,
            PolicyName,
            PolicyType,
            CustomerClass,
            SubClass,
            MinkWh,
            MaxkWh,
            MinKW,
            MaxKW,
            PercentAmount,
            IsActive
        )
    }
}