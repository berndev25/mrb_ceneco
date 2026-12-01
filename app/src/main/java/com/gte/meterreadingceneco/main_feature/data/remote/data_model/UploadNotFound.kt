package com.gte.meterreadingceneco.main_feature.data.remote.data_model

data class UploadNotFound(
    var ID:Int,
    var DownloadReference:String,
    var AccountID:String,
    var DLID:Int,
    var MeterSerialNo:String,
    var Remakrs:String,
    var ReadingDate:String
)
