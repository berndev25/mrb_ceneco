package com.gte.meterreadingceneco.main_feature.domain.repositories

import com.gte.meterreadingceneco.main_feature.data.local.entity.ExportRateComputation


interface IExportComputationRepository {
    suspend fun insertExportComputation(data: ExportRateComputation)
    suspend fun updateExportComputation(data: ExportRateComputation)
    suspend fun deleteExportComputation()
    suspend fun clearKeysExportComputation()
    suspend fun getExportComponentComputation(accountId:String):List<ExportRateComputation>
    suspend fun deleteExportComputation(accountID:String)
}