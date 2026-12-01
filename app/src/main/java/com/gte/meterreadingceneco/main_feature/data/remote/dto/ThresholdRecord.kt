package com.gte.meterreadingceneco.main_feature.data.remote.dto

import com.gte.meterreadingceneco.main_feature.data.local.entity.ThresholdEntity


data class ThresholdRecord(
    val CreatedBy: String,
    val CreatedDate: String,
    val Extra1: String,
    val Extra2: String,
    val Extra3: String,
    val Extra4: String,
    val Id: Int,
    val Notes1: String,
    val Notes2: String,
    val Notes3: String,
    val Notes4: String,
    val ReadingHighthreshold: Int,
    val ReadingLowthreshold: Int,
    val UpdatedBy: String,
    val UpdatedDate: String
){
    fun toThresholdEntity(): ThresholdEntity {
        return ThresholdEntity(
            0, ReadingHighthreshold, ReadingLowthreshold
        )
    }
}