package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gte.meterreadingceneco.main_feature.data.local.entity.ArrearsEntity

@Dao
interface ArrearsDao {
    @Insert
    suspend fun insertArrears(data: ArrearsEntity)

    @Query("SELECT * FROM arrears WHERE account_id =:accountId")
    fun getArrears(accountId:String):List<ArrearsEntity>

    @Query("DELETE FROM arrears")
    fun deleteAllArrears()

    @Query("DELETE FROM sqlite_sequence WHERE name = 'arrears' ")
    fun clearKeysArrears()
}