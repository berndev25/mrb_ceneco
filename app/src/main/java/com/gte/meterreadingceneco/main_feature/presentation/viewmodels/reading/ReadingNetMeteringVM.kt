package com.gte.meterreadingceneco.main_feature.presentation.viewmodels.reading

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.core.GenerationData
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.GenerationResult
import com.gte.meterreadingceneco.generate_bill_and_printing.domain.repository.INetMeteringReading
import com.gte.meterreadingceneco.main_feature.domain.use_case.KwhUseUseCase
import com.gte.meterreadingceneco.main_feature.domain.use_case.RateChargesUseCase
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.FieldRemarks
import com.gte.meterreadingceneco.main_feature.presentation.util.FourDecimalPlaces
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxCodeModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxComponentModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.use_case.Tax2306And7UseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReadingNetMeteringVM @Inject constructor(
    private val rateChargeUseCase: RateChargesUseCase,
    private val reading: INetMeteringReading,
    private val kwhUsedUseCase: KwhUseUseCase,
    private val tax2306And7UseCase: Tax2306And7UseCase
) : ViewModel() {
    val helperClass = FourDecimalPlaces()
    var billedAccount: Account? = null
    var generateReading = MutableLiveData<GenerationData>()
    var generateSoa = MutableLiveData<Boolean>()
    var isChangeMeter: Boolean = false

    //region generateReading

    @SuppressLint("NewApi")
    fun generateReading(
        account: Account,
        routesViewModel: RoutesViewModel,
        remarksData: FieldRemarks?
    ) {
        val kwh = kwhUsedUseCase.getKwhUsed(account,false)
            //helperClass.getKwh(account,false)
        viewModelScope.launch {
            reading.generateReading(
                rateChargeUseCase = rateChargeUseCase,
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
                        viewModelScope.launch(Dispatchers.Main) {
                            generateReading.value = GenerationData(
                                code = ConstantData.SUCESS_CODE,
                                message = "success",
                                isPrinting = results.data!!.isBillPrinting
                            )
                        }
                    }

                    is GenerationResult.Error -> {
                        viewModelScope.launch(Dispatchers.Main) {
                            if(ConstantData.MESSAGE_NO_RATE_SCHEDULE == results.data!!.message){
                                generateReading.value = GenerationData(
                                    code = ConstantData.NO_RATE_SCHEDULE_CODE,
                                    message = results.data.message,
                                    isPrinting = false
                                )
                            }else{
                                generateReading.value = GenerationData(
                                    code = ConstantData.INTERNAL_ERROR_CODE,
                                    message = results.data.message,
                                    isPrinting = false
                                )
                            }
                        }
                    }
                }
            }.launchIn(this)
        }
    }
    //endregion

    //region generateSOA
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