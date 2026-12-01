package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.presentation.data_model.FoundMeter


@Entity(tableName = "found_meters")
data class FoundMetersEntity(
    @PrimaryKey(autoGenerate = true) val id: Int,
    @ColumnInfo(name = "account_no") val accountNo: String,
    @ColumnInfo(name = "meter_serial_no") val meterSerialNo: String,
    @ColumnInfo(name = "kwh_used") val kwhUsed: String,
    @ColumnInfo(name = "date_read") val dateRead: String,
    @ColumnInfo(name = "latitude") val latitude: String,
    @ColumnInfo(name = "longitude") val longitude: String,
    @ColumnInfo(name = "remarks") val remarks: String,
    @ColumnInfo(name = "upload_status") val uploadStatus: Int,
    @ColumnInfo(name = "meter_brand") val meterBrand: String,
    @ColumnInfo(name = "reference") val downloadReference:String
) {
    fun toFoundMeter(): FoundMeter {
        return FoundMeter(
            id,
            accountNo,
            meterSerialNo,
            kwhUsed,
            dateRead,
            latitude,
            longitude,
            remarks,
            uploadStatus,
            meterBrand,
            downloadReference
        )
    }
}