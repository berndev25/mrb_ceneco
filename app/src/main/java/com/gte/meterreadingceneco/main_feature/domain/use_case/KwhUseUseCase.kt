package com.gte.meterreadingceneco.main_feature.domain.use_case

import com.gte.meterreadingceneco.main_feature.domain.repositories.IKwhUse
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import javax.inject.Inject

class KwhUseUseCase @Inject constructor(
    private val kwhUse: IKwhUse
) {
    fun getKwhUsed(account: Account, forExport: Boolean) : Double {
        return kwhUse.getKwhUsed(account, forExport)
    }
}