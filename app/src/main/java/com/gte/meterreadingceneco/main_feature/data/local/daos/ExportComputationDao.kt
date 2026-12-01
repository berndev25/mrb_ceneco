package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.gte.meterreadingceneco.main_feature.data.local.entity.ExportRateComputation

@Dao
interface ExportComputationDao {

    @Insert
    suspend fun insertExportComputation(data: ExportRateComputation)

    @Update
    suspend fun updateExportComputation(data: ExportRateComputation)

    @Query("DELETE FROM export_rate_computation")
    suspend fun deleteExportComputation()

    @Query("DELETE FROM sqlite_sequence WHERE name = 'export_rate_computation' ")
    suspend fun clearKeysExportComputation()

    @Query("SELECT * FROM export_rate_computation WHERE account_id =:accountId ORDER BY rate_segment_code,print_order")
    suspend fun getExportComponentComputation(accountId:String):List<ExportRateComputation>

    @Query("DELETE FROM export_rate_computation WHERE account_id =:accountID")
    suspend fun deleteExportComputation(accountID:String)
}
