package com.gte.meterreadingceneco.main_feature.data.repositories

import com.gte.meterreadingceneco.main_feature.data.local.daos.ExportComputationDao
import com.gte.meterreadingceneco.main_feature.data.local.entity.ExportRateComputation
import com.gte.meterreadingceneco.main_feature.domain.repositories.IExportComputationRepository

import javax.inject.Inject

class ExportComputationRepositoryImpl @Inject constructor(
    private val dao: ExportComputationDao
): IExportComputationRepository {
    override suspend fun insertExportComputation(data: ExportRateComputation) {
        dao.insertExportComputation(data)
    }

    override suspend fun updateExportComputation(data: ExportRateComputation) {
        dao.updateExportComputation(data)
    }

    override suspend fun deleteExportComputation() {
        dao.deleteExportComputation()
    }

    override suspend fun deleteExportComputation(accountID: String) {
        dao.deleteExportComputation(accountID)
    }

    override suspend fun clearKeysExportComputation() {
        dao.clearKeysExportComputation()
    }

    override suspend fun getExportComponentComputation(accountId: String): List<ExportRateComputation> {
        return dao.getExportComponentComputation(accountId)
    }
}