package com.gte.meterreadingceneco.main_feature.domain.util

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.gte.meterreadingceneco.main_feature.domain.models.PriorMonthSkedType
import java.util.Objects
import javax.inject.Inject


open class FormatData @Inject constructor(){
    open fun toJsonFormPriorMonthFromString(valueText: String): PriorMonthSkedType {
        val gson = GsonBuilder().create()
         return gson.fromJson(valueText, object :
                TypeToken<PriorMonthSkedType>(){}.type)
    }

    fun thresholdMessage(presentConsumption: Double,previousConsumption:Double,thresholdLevel:String) : String {
        return "Consumption(" + presentConsumption + " kwh) seems to be " + thresholdLevel + " than previous consumption " + previousConsumption + "kwh"
    }
}