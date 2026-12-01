package com.gte.meterreadingceneco.generate_bill_and_printing.domain.use_cases

import com.gte.meterreadingceneco.generate_bill_and_printing.domain.repository.charge_computations.IRateComponentCharge
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSchedules
import javax.inject.Inject
class RateComponentChargeUseCase @Inject constructor(
    private val componentCharge: IRateComponentCharge
) {
    fun getComponentCharge(
        rate: RateSchedules,
        account: Account,
        forExport: Boolean
    ): Double {
        return componentCharge.getComponentCharge(rate, account, forExport)
    }
}