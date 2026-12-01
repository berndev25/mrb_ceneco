package com.gte.meterreadingceneco.main_feature.domain.repositories

import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account


interface IKwhUse {
    fun getKwhUsed(account: Account, forExport: Boolean): Double
}