package com.gte.meterreadingceneco.main_feature.data.local.entity

data class LifeLineRecord(
    val Classification: String,
    val CreatedBy: String,
    val CreatedDate: String,
    val Extra1: String,
    val Extra2: String,
    val Extra3: String,
    val Extra4: String,
    val ID: Int,
    val IsActive: Boolean,
    val LifeLineConsumptionFrom: Int,
    val LifeLineConsumptionTo: Int,
    val LifeLineInDecimal: Double,
    val LifeLinePercentage: Double,
    val Notes1: String,
    val Notes2: String,
    val Notes3: String,
    val Notes4: String,
    val UpdatedBy: String,
    val UpdatedDate: String
){
    fun toLifeLineEntity():LifeLinePolicyEntity {
        return LifeLinePolicyEntity(
            pID = 0,
            ID = ID,
            Classification = Classification,
            LifeLineConsumptionFrom = LifeLineConsumptionFrom,
            LifeLineConsumptionTo = LifeLineConsumptionTo,
            LifeLinePercentage = LifeLinePercentage,
            LifeLineInDecimal = LifeLineInDecimal,
            IsActive = IsActive
        )
    }
}