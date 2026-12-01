package com.gte.meterreadingceneco.main_feature.data.local.entity

data class ReaderDetailRecord(
    val CreatedBy: String,
    val CreatedDate: String,
    val DeviceId: String,
    val Extra1: String,
    val Extra2: String,
    val Extra3: String,
    val Extra4: String,
    val Id: Int,
    val IsActive: Boolean,
    val Notes1: String,
    val Notes2: String,
    val Notes3: String,
    val Notes4: String,
    val ReaderId: String,
    val UpdatedBy: String,
    val UpdatedDate: String,
    val UserId: String
) {
    fun toReaderEntity(): ReaderDeviceEntity {
        return ReaderDeviceEntity(
            ID = 0,
            DeviceId = DeviceId,
            ReaderId = ReaderId
        )
    }
}