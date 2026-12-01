package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gte.meterreadingceneco.main_feature.data.local.entity.OmrRequestTypeEntity


@Dao
interface OMRTypeDao {
    @Insert
    suspend fun insertOMRRequestType(data: OmrRequestTypeEntity)
    @Query("SELECT * FROM billing_request_type")
    fun getOMRRequestType():List<OmrRequestTypeEntity>
    @Query("DELETE FROM billing_request_type")
    fun deleteOMRType()
    @Query("DELETE FROM sqlite_sequence WHERE name = 'billing_request_type' ")
    fun clearKeysOMRType()
}