package com.gte.meterreadingceneco.main_feature.domain.util

import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes

interface IRouteListener {
    fun onListener(route: Routes)
}