package com.gte.meterreadingceneco.analytics.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.gte.meterreadingceneco.analytics.data.local.AnalyticsDao
import com.gte.meterreadingceneco.analytics.domain.repository.IAnalyticsRepository
import com.gte.meterreadingceneco.main_feature.domain.util.CrypDataImpl
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import javax.inject.Inject

class AnalyticsRepositoryImpl @Inject constructor(
    private val dao: AnalyticsDao,
    private val dataImpl: CrypDataImpl
): IAnalyticsRepository{
    override suspend fun getAllAssignment(): List<Routes> {
        return dao.getAllAssignment().map {
            it.toRoutesData()
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun getAllAccounts(): List<Account> {
        return dao.getAllAccounts().map {
            val acc = it
            dataImpl.decrypt(acc)
            acc.toAccount()
        }
    }
}