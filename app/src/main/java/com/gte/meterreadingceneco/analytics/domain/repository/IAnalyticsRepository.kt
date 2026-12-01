package com.gte.meterreadingceneco.analytics.domain.repository

import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes


interface IAnalyticsRepository {
    suspend fun getAllAssignment():List<Routes>
    suspend fun getAllAccounts():List<Account>
}