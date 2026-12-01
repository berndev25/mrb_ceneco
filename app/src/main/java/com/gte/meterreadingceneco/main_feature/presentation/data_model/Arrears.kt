package com.gte.meterreadingceneco.main_feature.presentation.data_model

import com.gte.meterreadingceneco.main_feature.data.local.entity.ArrearsEntity


data class Arrears(
    var pID: Int,
    var ID: Int,
    var AccountID: String?,
    var BillNo: String?,
    var BillMonth: String?,
    var TotalKwh: Double,
    var PrevReading: Double,
    var CurrentReading: Double,
    var Consumption: Double,
    var BillAmount: Double,
    var TotalAmount: Double,
    var TxnStatus: String?,
    var Surcharge: Double
) {
    fun toArrearsEntity(): ArrearsEntity {
        return ArrearsEntity(
            pID,
            ID,
            AccountID,
            BillNo,
            BillMonth,
            TotalKwh,
            PrevReading,
            CurrentReading,
            Consumption,
            BillAmount,
            TotalAmount,
            TxnStatus,
            Surcharge
        )
    }
}
