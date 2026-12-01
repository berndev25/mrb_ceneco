package com.gte.meterreadingceneco.main_feature.domain.use_case

import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.models.ThresholdModel
import com.gte.meterreadingceneco.main_feature.domain.repositories.ILocalThresholdRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRemoteThresholdRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ThresholdUseCase @Inject constructor(
    private val repository: IRemoteThresholdRepository,
    private val localRepository: ILocalThresholdRepository
) {
    suspend fun fetchThreshold(token:String): Flow<ApiResponse<Results>> {
        return repository.fetchThreshold(token)
    }
    suspend fun getThreshold(): ThresholdModel? = localRepository.getThreshold()

    fun computeLowerThreshold(lowerPercentage: Double,previousConsumption: Double): Double {
        return previousConsumption - (previousConsumption * (lowerPercentage/100))
    }
    fun computeHigherThreshold(higherPercentage:Double,previousConsumption: Double): Double {
        return previousConsumption + (previousConsumption * (higherPercentage/100))
    }
}