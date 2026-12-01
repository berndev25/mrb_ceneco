package com.gte.meterreadingceneco.analytics.domain.usecase


import com.gte.meterreadingceneco.analytics.domain.repository.IAnalyticsRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import javax.inject.Inject

class AnalyticUseCase @Inject constructor(
    private val repository: IAnalyticsRepository
) {

    suspend fun getAllAssignment(): List<Routes> {
        return repository.getAllAssignment()
    }

    suspend fun getAllAccounts(): List<Account> {
        return repository.getAllAccounts()
    }

}