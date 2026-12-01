package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.models.ThresholdModel
import com.gte.meterreadingceneco.main_feature.domain.use_case.ThresholdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThresholdViewModel @Inject constructor(
    private val useCase: ThresholdUseCase
) : ViewModel()
{
    var apiThresholdState = MutableLiveData<ApiResponse<Results>>()
    var downloadCount: Int = 0
    var thresholdData: ThresholdModel? = null

    suspend fun fetchThreshold(token:String) {
        viewModelScope.launch(Dispatchers.IO) {
            useCase.fetchThreshold(token).map {
                viewModelScope.launch(Dispatchers.Main) {
                    apiThresholdState.value = it
                }
            }.launchIn(this)
        }
    }

    suspend fun getThreshold():ThresholdModel? = useCase.getThreshold()

    fun computeLowerThreshold(lowerPercentage: Double,previousConsumption: Double): Double {
        return useCase.computeLowerThreshold(lowerPercentage, previousConsumption)
    }
    fun computeHigherThreshold(higherPercentage:Double,previousConsumption: Double): Double {
        return useCase.computeHigherThreshold(higherPercentage, previousConsumption)
    }

    @Suppress("UNUSED_PARAMETER")
    fun getThresholdMessage(presentConsumption: Double, previousConsumption:Double, thresholdLevel:String): String{
        return if(thresholdLevel == "higher") {
            "WARNING: consumption is high"
        } else{
            "WARNING: consumption is low"
        }
    }
}