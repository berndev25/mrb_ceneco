package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ReaderDevice


@Entity(tableName = "reader_device")
data class ReaderDeviceEntity(
    @PrimaryKey(autoGenerate = true) var ID: Int,
    @ColumnInfo(name = "device_id") var DeviceId: String,
    @ColumnInfo(name = "reader_id") var ReaderId: String
){
    fun toReaderData(): ReaderDevice {
        return ReaderDevice(
            ID, DeviceId, ReaderId
        )
    }
}
