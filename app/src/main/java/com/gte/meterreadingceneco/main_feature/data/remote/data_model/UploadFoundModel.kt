package com.gte.meterreadingceneco.main_feature.data.remote.data_model

data class UploadFoundModel(
    var MeterSerialNo:String,
    var CurrentReading:Double,
    var ReadingDate:String,
    var Remakrs:String,
    var Coordinates:String,
    var DownloadReference:String
)
