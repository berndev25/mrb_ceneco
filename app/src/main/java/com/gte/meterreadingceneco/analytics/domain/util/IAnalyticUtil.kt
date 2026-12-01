package com.gte.meterreadingceneco.analytics.domain.util

import com.gte.meterreadingceneco.analytics.domain.data_model.FilterAnalyticModel
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account

interface IAnalyticUtil {
    fun filterAnalytics(list: List<Account>, filterData: FilterAnalyticModel): List<Account>
    fun checkValidFilter(filterData: FilterAnalyticModel): Boolean
}