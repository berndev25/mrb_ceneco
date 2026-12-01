package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSchedules


@Entity(tableName = "rates_schedule")
data class RatesSchedulesEntity(
    @PrimaryKey(autoGenerate = true) var pID: Int,
    @ColumnInfo(name = "rates_id") var ID: Int,
    @ColumnInfo(name = "rate_code") var RateCode: String,
    @ColumnInfo(name = "rate_segment_code") var RateSegmentCode: Int,
    @ColumnInfo(name = "rate_segment") var RateSegment: String,
    @ColumnInfo(name = "rate_component") var RateComponent: String,
    @ColumnInfo(name = "print_order") var PrintOrder: Int,
    @ColumnInfo(name = "account_classification") var AccountClassification: String,
    @ColumnInfo(name = "rate_sched_type") var RateSchedType: String,
    //@ColumnInfo(name = "amount") var Amount: Double,
    @ColumnInfo(name = "amount") var Amount: String,
    @ColumnInfo(name = "is_discount") var IsDiscount: Boolean,
    @ColumnInfo(name = "is_over_under") var IsOverUnder: Boolean,
    @ColumnInfo(name = "is_export") var IsExport: Boolean,
    @ColumnInfo(name = "is_priority") var IsPriority: Boolean,
    @ColumnInfo(name = "rate_status") var RateStatus: String,
    @ColumnInfo(name = "rate_component_details") var RateComponentDetails: String,
    @ColumnInfo(name = "rate_schedule_status") var RateScheduleStatus: String,
    @ColumnInfo(name = "date_from") var DateFrom: String,
    @ColumnInfo(name = "date_to") var DateTo: String,
    @ColumnInfo(name = "bill_month") var BillMonth: String,
    @ColumnInfo(name = "segment_code_ref") var Extra1: String,
    @ColumnInfo(name = "extra2") var Extra2: String,
    @ColumnInfo(name = "extra3") var Extra3: String,
    @ColumnInfo(name = "extra4") var Extra4: String
) {
    fun toRateSchedule(): RateSchedules {
        return RateSchedules(
            pID,
            ID,
            RateCode,
            RateSegmentCode,
            RateSegment,
            RateComponent,
            PrintOrder,
            AccountClassification,
            RateSchedType,
            Amount.toDouble(),
            IsDiscount,
            IsOverUnder,
            IsExport,
            IsPriority,
            RateStatus,
            RateComponentDetails,
            RateScheduleStatus,
            DateFrom,
            DateTo,
            BillMonth,
            Extra1,
            Extra2,
            Extra3,
            Extra4
        )
    }
}
