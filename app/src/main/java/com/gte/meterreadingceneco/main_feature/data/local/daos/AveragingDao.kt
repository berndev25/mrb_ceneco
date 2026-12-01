package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gte.meterreadingceneco.main_feature.data.local.entity.AverageConsumptionEntity

@Dao
interface AveragingDao {
    @Insert
    suspend fun insertAveraging(data: AverageConsumptionEntity)
    @Query("DELETE FROM average_consumption")
    fun deleteAllAveraging()
    @Query("DELETE FROM sqlite_sequence WHERE name = 'average_consumption' ")
    fun clearKeysAveraging()
    @Query("SELECT * FROM average_consumption WHERE account_id =:accountId")
    fun getAveraging(accountId:String):List<AverageConsumptionEntity>
//    @Query("SELECT * FROM average_consumption WHERE account_id =:accountId")
//    fun averageConsumption(accountId:String): AverageConsumptionEntity?
    @Query("SELECT * FROM average_consumption WHERE account_id =:accountId")
    fun averageConsumption(accountId:String): List<AverageConsumptionEntity>
}