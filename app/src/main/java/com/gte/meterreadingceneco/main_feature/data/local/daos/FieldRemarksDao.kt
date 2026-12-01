package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gte.meterreadingceneco.main_feature.data.local.entity.RemarksEntity

@Dao
interface FieldRemarksDao {
    @Insert
    suspend fun insertRemarks(remarksModel: RemarksEntity)

    @Query("DELETE FROM reading_remarks")
    fun deleteRemarks()

    @Query("DELETE FROM sqlite_sequence WHERE name = 'reading_remarks' ")
    fun clearKeysRemarks()
    @Query("SELECT * FROM reading_remarks ORDER BY pID")
    fun remarksListLive(): LiveData<List<RemarksEntity>>
}