package com.gte.meterreadingceneco.main_feature.presentation.data_model

import com.gte.meterreadingceneco.main_feature.data.local.entity.RemarksEntity


data class FieldRemarks(
    var pID: Int,
    var ReasonCode: String,
    var ReasonDesc: String,
    var HasGenerateBill: Boolean,
    var HasBillPrinting: Boolean,
    var IsActive: Boolean
) {
    fun toEntity(): RemarksEntity {
        return RemarksEntity(
            pID, ReasonCode, ReasonDesc, HasGenerateBill, HasBillPrinting, IsActive
        )
    }
}
