package com.gte.meterreadingceneco.analytics.domain.util

import com.gte.meterreadingceneco.analytics.domain.data_model.FilterAnalyticModel

interface IFilterAnalytic {
    fun onFilterSelected(data: FilterAnalyticModel)
}