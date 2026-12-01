package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.presentation.data_model.SeniorPolicy


@Entity(tableName = "account_policy")
data class PolicyEntity(
    @PrimaryKey(autoGenerate = true) var pID: Int,
    @ColumnInfo(name = "sc_id") var ID: Int,
    @ColumnInfo(name = "policy_code") var PolicyCode: String,
    @ColumnInfo(name = "policy_name") var PolicyName: String,
    @ColumnInfo(name = "policy_type") var PolicyType: String,
    @ColumnInfo(name = "account_classification") var CustomerClass: String,
    @ColumnInfo(name = "sub_classification") var SubClass: String,
    @ColumnInfo(name = "min_kwh") var MinkWh: Double,
    @ColumnInfo(name = "max_kwh") var MaxkWh: Double,
    @ColumnInfo(name = "min_kw") var MinKW: Double,
    @ColumnInfo(name = "max_kw") var MaxKW: Double,
    @ColumnInfo(name = "percent_amount") var PercentAmount: Double,
    @ColumnInfo(name = "is_active") var IsActive: Boolean
) {
    fun toSeniorPolicy(): SeniorPolicy {
        return SeniorPolicy(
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
