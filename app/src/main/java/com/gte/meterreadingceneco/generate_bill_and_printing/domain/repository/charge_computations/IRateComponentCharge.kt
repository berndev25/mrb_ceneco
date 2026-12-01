package com.gte.meterreadingceneco.generate_bill_and_printing.domain.repository.charge_computations

import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSchedules

//CONTRACT FOUND IN generate_bill_and_printing package
// UNDER repository/charge_computations
interface IRateComponentCharge {
    fun getComponentCharge(
        rate: RateSchedules,
        account: Account,
        forExport: Boolean
    ): Double
}