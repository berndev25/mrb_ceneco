package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gte.meterreadingceneco.main_feature.data.local.entity.ThresholdEntity


@Dao
interface ThresholdDao {
    @Insert
    suspend fun insertThreshold(thresholdEntity: ThresholdEntity)

    @Query("SELECT * FROM thresholds")
    suspend fun getThreshold(): ThresholdEntity?

    @Query("DELETE FROM thresholds")
    suspend fun deleteThresholds()

    @Query("DELETE FROM sqlite_sequence WHERE name = 'thresholds' ")
    suspend fun clearKeysArrears()

}