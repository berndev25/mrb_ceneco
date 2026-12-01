package com.gte.meterreadingceneco.found_meters.domain

data class FoundForm(
    var meterBrand:String,
    var meterSerial:String,
    var inputtedReading:String,
    var remarks:String,
    var routeCode:String
)
