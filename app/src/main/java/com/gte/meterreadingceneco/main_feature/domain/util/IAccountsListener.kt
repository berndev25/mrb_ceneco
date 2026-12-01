package com.gte.meterreadingceneco.main_feature.domain.util

import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account


interface IAccountsListener {
    fun onSelectedAccounts(account: Account?)
}