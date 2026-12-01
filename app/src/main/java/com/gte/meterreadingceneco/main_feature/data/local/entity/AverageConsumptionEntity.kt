package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.presentation.data_model.AverageConsumption


@Entity(tableName = "average_consumption")
data class AverageConsumptionEntity(
    @PrimaryKey(autoGenerate = true) var pID: Int,
    @ColumnInfo(name = "a_id") var ID: Int,
    @ColumnInfo(name = "account_id") var AccountID: String?,
    @ColumnInfo(name = "account_profile_id") var AccountsProfileID: Int,
    @ColumnInfo(name = "total_kwh") var TotalKwh: Double,
    @ColumnInfo(name = "consumption") var Consumption: Double,
    @ColumnInfo(name = "is_average_reading") var IsAverageReading: Boolean
) {
    fun toAverageConsumption(): AverageConsumption {
        return AverageConsumption(
            pID = pID,
            ID, AccountID, AccountsProfileID, TotalKwh, Consumption, IsAverageReading
        )
    }
}
