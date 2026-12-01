package com.gte.meterreadingceneco.main_feature.data.repositories
import com.gte.meterreadingceneco.main_feature.domain.repositories.IKwhUse
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.util.FourDecimalPlaces
import javax.inject.Inject

class KwhUseImpl @Inject constructor() : IKwhUse {
    override fun getKwhUsed(account: Account, forExport: Boolean): Double {
        val kwhUsed: Double = if (forExport) {
            account.ExportConsumption * account.Multiplier
        } else {
            account.Consumption!!.toDouble() * account.Multiplier + account.Coreloss
        }

        return FourDecimalPlaces().decimalPlaces(kwhUsed, false)
    }
}