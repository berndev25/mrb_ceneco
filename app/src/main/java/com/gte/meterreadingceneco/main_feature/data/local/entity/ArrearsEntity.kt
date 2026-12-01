package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Arrears


@Entity(tableName = "arrears")
data class ArrearsEntity(
    @PrimaryKey(autoGenerate = true) var pID: Int,
    @ColumnInfo(name = "acc_id") var ID: Int,
    @ColumnInfo(name = "account_id") var AccountID: String?,
    @ColumnInfo(name = "bill_no") var BillNo: String?,
    @ColumnInfo(name = "bill_month") var BillMonth: String?,
    @ColumnInfo(name = "total_kwh") var TotalKwh: Double,
    @ColumnInfo(name = "prev_reading") var PrevReading: Double,
    @ColumnInfo(name = "current_reading") var CurrentReading: Double,
    @ColumnInfo(name = "consumption") var Consumption: Double,
    @ColumnInfo(name = "bill_amount") var BillAmount: Double,
    @ColumnInfo(name = "total_amount") var TotalAmount: Double,
    @ColumnInfo(name = "txn_status") var TxnStatus: String?,
    @ColumnInfo(name = "surcharge") var Surcharge: Double
) {
    fun toArrears(): Arrears {
        return Arrears(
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
