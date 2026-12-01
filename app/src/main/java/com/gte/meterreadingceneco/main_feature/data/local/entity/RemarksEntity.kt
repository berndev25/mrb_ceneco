package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.presentation.data_model.FieldRemarks


@Entity(tableName = "reading_remarks")
data class RemarksEntity(
    @PrimaryKey(autoGenerate = true) var pID: Int,
    @ColumnInfo(name = "reason_code") var ReasonCode: String,
    @ColumnInfo(name = "reason_desc") var ReasonDesc: String,
    @ColumnInfo(name = "has_gen_bill") var HasGenerateBill: Boolean,
    @ColumnInfo(name = "has_bill_printing") var HasBillPrinting: Boolean,
    @ColumnInfo(name = "is_active") var IsActive: Boolean
) {
    fun toFieldRemark(): FieldRemarks {
        return FieldRemarks(
            pID, ReasonCode, ReasonDesc, HasGenerateBill, HasBillPrinting, IsActive
        )
    }
}
