package com.gte.meterreadingceneco.main_feature.presentation.data_model

import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesSchedulesEntity

data class RateSchedules(
    var pID: Int,
    var ID: Int,
    var RateCode: String,
    var RateSegmentCode: Int,
    var RateSegment: String,
    var RateComponent: String,
    var PrintOrder: Int,
    var AccountClassification: String,
    var RateSchedType: String,
    var Amount: Double,
    var IsDiscount: Boolean,
    var IsOverUnder: Boolean,
    var IsExport: Boolean,
    var IsPriority: Boolean,
    var RateStatus: String,
    var RateComponentDetails: String,
    var RateScheduleStatus: String,
    var DateFrom: String,
    var DateTo: String,
    var BillMonth: String,
    var Extra1: String,
    var Extra2: String,
    var Extra3: String,
    var Extra4: String
) {
    fun toEntity(): RatesSchedulesEntity {
        return RatesSchedulesEntity(
            pID,
            ID,
            RateCode,
            RateSegmentCode,
            RateSegment,
            RateComponent,
            PrintOrder,
            AccountClassification,
            RateSchedType,
            Amount.toString(),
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
