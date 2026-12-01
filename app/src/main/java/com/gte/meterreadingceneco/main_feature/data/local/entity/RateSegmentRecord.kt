package com.gte.meterreadingceneco.main_feature.data.local.entity

data class RateSegmentRecord(
    val CreatedBy: String,
    val CreatedDate: String,
    val Details: String,
    val Extra1: String,
    val Extra2: String,
    val Extra3: String,
    val Extra4: String,
    val ID: Int,
    val IsActive: Boolean,
    val Notes1: String,
    val Notes2: String,
    val Notes3: String,
    val Notes4: String,
    val PrintOrder: Int,
    val RateSegmentCode: Int,
    val RateSegmentName: String,
    val UpdatedBy: String,
    val UpdatedDate: String
){
    fun toRateSegmentEntity():RateSegmentEntity {
        return RateSegmentEntity(
            pID = 0,
            ID = ID,
            RateSegmentCode = RateSegmentCode,
            RateSegmentName = RateSegmentName,
            PrintOrder = PrintOrder
        )
    }
}