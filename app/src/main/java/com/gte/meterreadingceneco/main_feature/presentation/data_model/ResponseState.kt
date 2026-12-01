package com.gte.meterreadingceneco.main_feature.presentation.data_model

import com.gte.meterreadingceneco.core.util.EnumClass

data class ResponseState(
    var statusState: EnumClass.RESPONSE_STATUS,
    var message:String,
    var statusCode: String,
    var isFinish:Boolean,
    var action:String
)
