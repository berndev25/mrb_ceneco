package com.gte.meterreadingceneco.main_feature.data.repositories


import com.gte.meterreadingceneco.main_feature.data.local.daos.ThresholdDao
import com.gte.meterreadingceneco.main_feature.domain.models.ThresholdModel
import com.gte.meterreadingceneco.main_feature.domain.repositories.ILocalThresholdRepository
import javax.inject.Inject

class LocalThresholdRepositoryImpl @Inject constructor(
    private val dao: ThresholdDao
) : ILocalThresholdRepository {
    override suspend fun getThreshold(): ThresholdModel? {
        return dao.getThreshold()?.toThreshold()
    }
}