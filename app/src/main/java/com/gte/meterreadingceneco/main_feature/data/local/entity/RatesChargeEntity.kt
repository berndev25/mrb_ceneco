package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rates_charges")
data class RatesChargeEntity(
    @PrimaryKey(autoGenerate = true) var ID: Int,
    @ColumnInfo(name = "account_id") var AccountId: String,
    @ColumnInfo(name = "rate_segment_code") var RateSegmentCode: Int,
    @ColumnInfo(name = "rate_component") var RateComponent: String,
    @ColumnInfo(name = "print_order") var PrintOrder: Int,
    @ColumnInfo(name = "amount") var Amount: Double,
    @ColumnInfo(name = "component_detail") var ComponentDetail: String,
    @ColumnInfo(name = "charge_amount") var ChargeAmount: Double
)
