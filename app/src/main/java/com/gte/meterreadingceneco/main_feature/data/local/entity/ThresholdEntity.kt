package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.domain.models.ThresholdModel


@Entity(tableName = "thresholds")
data class ThresholdEntity(
    @PrimaryKey(autoGenerate = true) var pID: Int,
    @ColumnInfo(name = "high_threshold") var ReadingHighthreshold: Int,
    @ColumnInfo(name = "low_threshold") var ReadingLowthreshold: Int
){
    fun toThreshold(): ThresholdModel {
        return ThresholdModel(
            ReadingHighthreshold, ReadingLowthreshold
        )
    }
}
