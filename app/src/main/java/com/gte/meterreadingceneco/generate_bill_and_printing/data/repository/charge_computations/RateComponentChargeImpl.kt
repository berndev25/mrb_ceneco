package com.gte.meterreadingceneco.generate_bill_and_printing.data.repository.charge_computations

import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.domain.repositories.IKwhUse
import com.gte.meterreadingceneco.generate_bill_and_printing.domain.repository.charge_computations.IRateComponentCharge
import com.gte.meterreadingceneco.main_feature.domain.util.FormatData
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSchedules
import com.gte.meterreadingceneco.main_feature.presentation.util.FourDecimalPlaces

import javax.inject.Inject


class RateComponentChargeImpl @Inject constructor(
    private val kwhUse: IKwhUse,
    private val formatData: FormatData
): IRateComponentCharge {
    override fun getComponentCharge(
        rate: RateSchedules,
        account: Account,
        forExport: Boolean
    ): Double {
        var charge = 0.0
        when (rate.RateSchedType) {
            ConstantData.PERKMO,
            ConstantData.PERMO -> {
                charge = rate.Amount
            }
            ConstantData.PERKWH -> {
                val kwh: Double = kwhUse.getKwhUsed(account, forExport)
                charge = rate.Amount * kwh
            }

            ConstantData.PERKWHDASHPrevMo,
            ConstantData.PERKWHPrevMo -> {
                charge = account.PrevMonthKwh * rate.Amount
            }

            ConstantData.PERKW -> {
                charge = account.DemandKW * rate.Amount
            }
            ConstantData.PERKWHPriorMo -> {
                account.Notes1?.let { n ->
                    if(n.isNotBlank()) {
                        val priorMonthData = formatData.toJsonFormPriorMonthFromString(n).firstOrNull()
                        priorMonthData?.let { p ->
                            charge = if(forExport){
                                p.PriorExportReading.toDouble() * rate.Amount
                            }else{
                                p.PriorTotalKwh.toDouble() * rate.Amount
                            }
                        }
                    }
                }
            }
        }

        return charge
        //return FourDecimalPlaces().decimalPlaces(charge, false)
    }
}