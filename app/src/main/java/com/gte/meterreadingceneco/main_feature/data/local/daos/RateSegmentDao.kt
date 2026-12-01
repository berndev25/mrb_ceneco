package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gte.meterreadingceneco.main_feature.data.local.entity.RateSegmentEntity

@Dao
interface RateSegmentDao {
    @Insert
    suspend fun insertSegment(rateSegmentEntity: RateSegmentEntity)

    @Query("SELECT * FROM segments ORDER BY print_order")
    suspend fun getSegment():List<RateSegmentEntity>

    @Query("DELETE FROM segments")
    fun deleteSegment()

    @Query("DELETE FROM sqlite_sequence WHERE name = 'segments'")
    fun clearKeysSegment()
}