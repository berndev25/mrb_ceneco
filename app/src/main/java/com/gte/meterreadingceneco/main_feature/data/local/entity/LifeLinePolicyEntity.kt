package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.presentation.data_model.LifeLineModel


@Entity(tableName = "lifeline_policy")
data class LifeLinePolicyEntity(
    @PrimaryKey(autoGenerate = true) var pID: Int,
    @ColumnInfo(name = "l_id") var ID: Int,
    @ColumnInfo(name = "classification") var Classification: String,
    @ColumnInfo(name = "lifeline_consumption_from") var LifeLineConsumptionFrom: Int,
    @ColumnInfo(name = "lifeline_consumption_to") var LifeLineConsumptionTo: Int,
    @ColumnInfo(name = "percentage") var LifeLinePercentage: Double,
    @ColumnInfo(name = "percentage_in_decimal") var LifeLineInDecimal: Double,
    @ColumnInfo(name = "is_active") var IsActive: Boolean
) {
    fun toLifeLineModel(): LifeLineModel {
        return LifeLineModel(
            pID = pID,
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
