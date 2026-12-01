package com.gte.meterreadingceneco.main_feature.presentation.data_model

data class LifeLineModel(
    var pID: Int,
    var ID: Int,
    var Classification: String,
    var LifeLineConsumptionFrom: Int,
    var LifeLineConsumptionTo: Int,
    var LifeLinePercentage: Double,
    var LifeLineInDecimal: Double,
    var IsActive: Boolean
)
