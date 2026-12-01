package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gte.meterreadingceneco.main_feature.data.local.entity.FoundMetersEntity

@Dao
interface FoundMetersDao {
    @Insert
    fun insertAccounts(vararg accounts: FoundMetersEntity)

    @Query("SELECT * FROM found_meters")
    fun getAccountList(): LiveData<List<FoundMetersEntity>>
    @Query("SELECT COUNT(id) FROM found_meters")
    suspend fun getNumberOfFoundMeters():Int
    @Query("DELETE FROM found_meters")
    fun deleteFoundMeter()

    @Query("DELETE FROM sqlite_sequence WHERE name = 'found_meters' ")
    fun clearKeys()

    @Query("UPDATE found_meters SET upload_status = 1 WHERE meter_serial_no =:meterSerial")
    suspend fun updateUploadStatus(meterSerial:String)
}