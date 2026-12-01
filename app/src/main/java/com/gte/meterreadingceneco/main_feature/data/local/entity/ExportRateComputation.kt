package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "export_rate_computation")
data class ExportRateComputation(
    @PrimaryKey(autoGenerate = true) var ID: Int,
    @ColumnInfo(name = "account_id") var AccountId: String,
    @ColumnInfo(name = "rate_segment_code") var RateSegmentCode: Int,
    @ColumnInfo(name = "rate_component") var RateComponent: String,
    @ColumnInfo(name = "print_order") var PrintOrder: Int,
    @ColumnInfo(name = "amount") var Amount: Double,
    @ColumnInfo(name = "number_sign") var NumberSign: Int,
    @ColumnInfo(name = "charge_amount") var ChargeAmount: Double,
    @ColumnInfo(name = "component_detail") var ComponentDetail: String,
)

// note: NumberSign = 0(negative) 1(positive)