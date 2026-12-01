package com.gte.meterreadingceneco.tax_2306_2307.presentation

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesChargeEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.tax_2306_2307.domain.Data2306And7
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxCodeModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxComponentModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.use_case.Tax2306And7UseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class Tax2306And7ViewModel @Inject constructor(
    private val useCase: Tax2306And7UseCase
): ViewModel()
{
    var taxCodeApiState = MutableLiveData<ApiResponse<Results>>()
    var taxComponentApiState = MutableLiveData<ApiResponse<Results>>()

    suspend fun fetchTaxCode(token:String) {
        viewModelScope.launch(Dispatchers.IO){
            useCase.fetchTaxCode(token).map {
                viewModelScope.launch(Dispatchers.Main) {
                    taxCodeApiState.value = it
                }
            }.launchIn(this)
        }
    }

    suspend fun fetchTaxComponent(token: String) {
        viewModelScope.launch(Dispatchers.IO){
            useCase.fetchTaxComponent(token,1, 500).map {
                viewModelScope.launch(Dispatchers.Main) {
                    taxComponentApiState.value = it
                }
            }.launchIn(this)
        }
    }

    suspend fun getTaxCode(): List<TaxCodeModel> = useCase.getTaxCode(isActive = true,true)
    suspend fun getTaxComponent(): List<TaxComponentModel> = useCase.getTaxComponent()
    fun constructed2306And7(
        rateCharges: List<RatesChargeEntity>,
        listTaxCode2306: List<TaxCodeModel>,
        listTaxComponent2306: List<TaxComponentModel>
    ): List<Data2306And7> = useCase.constructed2306And7(
        rateCharges, listTaxCode2306, listTaxComponent2306
        )
}