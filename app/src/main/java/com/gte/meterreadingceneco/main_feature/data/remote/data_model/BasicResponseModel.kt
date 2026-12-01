package com.gte.meterreadingceneco.main_feature.data.remote.data_model

data class BasicResponseModel(
    var result_msg:String,
    var result_code:Int,
    var page_no:Int,
    var total_page_count:Int,
    var no_of_records:Int,
    var page_size:Int
)
