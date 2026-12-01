package com.gte.meterreadingceneco.main_feature.domain.models

data class PriorMonthSkedTypeItem(
    val PriorBillMonth: String,
    val PriorExportReading: Int,
    val PriorTotalKwh: Int,
    val RateComponent: String
)