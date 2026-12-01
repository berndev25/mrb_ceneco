package com.gte.meterreadingceneco.main_feature.presentation.viewmodels.reading

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.core.util.GenerationResult
import com.gte.meterreadingceneco.generate_bill_and_printing.domain.repository.IResidentialReading
import com.gte.meterreadingceneco.main_feature.domain.use_case.KwhUseUseCase
import com.gte.meterreadingceneco.main_feature.domain.use_case.RateChargesUseCase
import com.gte.meterreadingceneco.main_feature.domain.util.FormatData
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.FieldRemarks
import com.gte.meterreadingceneco.main_feature.presentation.util.HelperClass
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxCodeModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxComponentModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.use_case.Tax2306And7UseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReadingResidentialVM @Inject constructor(
    private val rateChargeUseCase: RateChargesUseCase,
    private val reading: IResidentialReading,
    private val kwhUsedUseCase: KwhUseUseCase,
    private val formatData: FormatData,
    private val tax2306And7UseCase: Tax2306And7UseCase
) : ViewModel() {

    var isChangeMeter: Boolean = false
    var billedAccount: Account? = null
    var generateReading = MutableLiveData<Boolean>()
    var generateSoa = MutableLiveData<Boolean>()
    private val helperClass = HelperClass()

    //region GENERATE READING
    fun generateReading(
        account: Account,
        routesViewModel: RoutesViewModel,
        remarksData: FieldRemarks?
    )
    {
        val kwh = kwhUsedUseCase.getKwhUsed(account,false)
            //helperClass.getKwh(account,false)
        viewModelScope.launch {
            reading.generateReading(
                rateChargeRepository = rateChargeUseCase,
                account = account,
                routesViewModel= routesViewModel,
                remarksData = remarksData,
                kwh = kwh
            ).map { results ->

                when(results) {
                    is GenerationResult.Loading -> {

                    }

                    is GenerationResult.Success -> {
                        billedAccount = results.data?.account
                        generateReading.postValue(
                            results.data!!.isBillPrinting
                        )
                    }

                    is GenerationResult.Error -> {
                        generateReading.postValue(
                            false
                        )
                    }
                }
            }.launchIn(this)
        }
    }
    //endregion

    //region PRINT READING
    fun printReading(account: Account,
                     routesViewModel: RoutesViewModel,
                     remarksData: FieldRemarks?,
                     context: Context,
                     printerName:String,
                     listTaxCode2306 : List<TaxCodeModel>,
                     listTaxComponent2306: List<TaxComponentModel>
    )
    {
        val kwh = kwhUsedUseCase.getKwhUsed(account,false)

            //helperClass.getKwh(account,false)
        viewModelScope.launch {
            val rateCharges = rateChargeUseCase.getCharges(account.AccountID!!)
            val data2306 = tax2306And7UseCase.constructed2306And7(
                rateCharges = rateCharges,
                listTaxCode2306,
                listTaxComponent2306
            )

            delay(500)
            reading.printReading(
                rateCharges = rateCharges,
                account = account,
                routesViewModel = routesViewModel,
                remarksData = remarksData,
                kwh = kwh,
                context = context,
                printerName = printerName,
                data2306List = data2306
            ).map {results ->
                when(results) {
                    is GenerationResult.Loading -> {

                    }

                    is GenerationResult.Success -> {
                        generateSoa.postValue(
                            true
                        )
                    }

                    is GenerationResult.Error -> {
                        generateSoa.postValue(
                            false
                        )
                    }
                }
            }.launchIn(this)
        }
    }
    //endregion

}