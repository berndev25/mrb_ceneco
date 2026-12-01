package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSegmentModel


@Entity(tableName = "segments")
data class RateSegmentEntity(
    @PrimaryKey(autoGenerate = true) var pID: Int,
    @ColumnInfo(name = "rates_id") var ID: Int,
    @ColumnInfo(name = "segment_code") var RateSegmentCode:Int,
    @ColumnInfo(name = "segment_name") var RateSegmentName:String,
    @ColumnInfo(name = "print_order") var PrintOrder: Int
){
    fun toRateSegmentModel(): RateSegmentModel {
        return RateSegmentModel(
            pID, ID, RateSegmentCode, RateSegmentName, PrintOrder
        )
    }
}
