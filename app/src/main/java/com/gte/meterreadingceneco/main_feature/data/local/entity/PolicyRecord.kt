package com.gte.meterreadingceneco.main_feature.data.local.entity

data class PolicyRecord(
    val CreatedBy: String,
    val CreatedDate: String,
    val CustomerClass: String,
    val Extra1: String,
    val Extra2: String,
    val Extra3: String,
    val Extra4: String,
    val ID: Int,
    val IsActive: Boolean,
    val MaxKW: Double,
    val MaxkWh: Double,
    val MinKW: Double,
    val MinkWh: Double,
    val Notes1: String,
    val Notes2: String,
    val Notes3: String,
    val Notes4: String,
    val PercentAmount: Double,
    val PolicyCode: String,
    val PolicyName: String,
    val PolicyType: String,
    val SubClass: String,
    val UpdatedBy: String,
    val UpdatedDate: String
) {
    fun toPolicyEntity():PolicyEntity {
        return PolicyEntity(
            pID = 0,
            ID = ID,
            PolicyCode = PolicyCode,
            PolicyName = PolicyName,
            PolicyType = PolicyType,
            CustomerClass = CustomerClass,
            SubClass = SubClass,
            MinkWh = MinkWh,
            MaxkWh = MaxkWh,
            MinKW = MinKW,
            MaxKW = MaxKW,
            PercentAmount = PercentAmount,
            IsActive = IsActive
        )
    }
}