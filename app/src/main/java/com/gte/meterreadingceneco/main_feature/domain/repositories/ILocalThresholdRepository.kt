package com.gte.meterreadingceneco.main_feature.domain.repositories

import com.gte.meterreadingceneco.main_feature.domain.models.ThresholdModel


interface ILocalThresholdRepository {
    suspend fun getThreshold(): ThresholdModel?
}