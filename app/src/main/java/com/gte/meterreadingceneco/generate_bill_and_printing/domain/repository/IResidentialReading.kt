package com.gte.meterreadingceneco.generate_bill_and_printing.domain.repository

import android.content.Context
import com.gte.meterreadingceneco.core.util.GenerationResult
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesChargeEntity
import com.gte.meterreadingceneco.main_feature.domain.use_case.RateChargesUseCase
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.FieldRemarks
import com.gte.meterreadingceneco.main_feature.presentation.data_model.GenerationBillState
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.Data2306And7
import kotlinx.coroutines.flow.Flow

interface IResidentialReading {
    suspend fun generateReading(
        rateChargeRepository: RateChargesUseCase,
        account: Account,
        routesViewModel: RoutesViewModel,
        remarksData: FieldRemarks?,
        kwh: Double
    ): Flow<GenerationResult<GenerationBillState>>

    suspend fun printReading(
        rateCharges: List<RatesChargeEntity>,
        account: Account,
        routesViewModel: RoutesViewModel,
        remarksData: FieldRemarks?,
        kwh: Double,
        context: Context,
        printerName: String,
        data2306List: List<Data2306And7>
    ): Flow<GenerationResult<GenerationBillState>>
}