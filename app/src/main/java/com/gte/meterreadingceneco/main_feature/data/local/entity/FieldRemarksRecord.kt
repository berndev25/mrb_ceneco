package com.gte.meterreadingceneco.main_feature.data.local.entity

data class FieldRemarksRecord(
    val CreatedBy: String,
    val CreatedDate: String,
    val Extra1: String,
    val Extra2: String,
    val Extra3: String,
    val Extra4: String,
    val HasBillPrinting: Boolean,
    val HasGenerateBill: Boolean,
    val ID: Int,
    val IsActive: Boolean,
    val Notes1: String,
    val Notes2: String,
    val Notes3: String,
    val Notes4: String,
    val ReasonCode: String,
    val ReasonDesc: String,
    val UpdatedBy: String,
    val UpdatedDate: String
) {
    fun toEntity(): RemarksEntity {
        return RemarksEntity(
            pID = 0,
            ReasonCode, ReasonDesc, HasGenerateBill, HasBillPrinting, IsActive
        )
    }
}