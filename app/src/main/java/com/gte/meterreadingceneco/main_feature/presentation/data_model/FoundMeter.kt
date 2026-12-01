package com.gte.meterreadingceneco.main_feature.presentation.data_model

import com.gte.meterreadingceneco.main_feature.data.local.entity.FoundMetersEntity


data class FoundMeter(
    val id: Int,
    val accountNo: String,
    val meterSerialNo: String,
    val kwhUsed: String,
    val dateRead: String,
    val latitude: String,
    val longitude: String,
    val remarks: String,
    val uploadStatus: Int,
    val meterBrand: String,
    val downloadReference:String
) {
    fun toEntity(): FoundMetersEntity {
        return FoundMetersEntity(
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
