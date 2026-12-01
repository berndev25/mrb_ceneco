package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gte.meterreadingceneco.main_feature.data.local.entity.LifeLinePolicyEntity

@Dao
interface LifeLinePolicyDao {
    @Insert
    suspend fun insertLifeLine(data: LifeLinePolicyEntity)

    @Query("DELETE FROM lifeline_policy")
    fun deleteLifeLinePolicy()

    @Query("DELETE FROM sqlite_sequence WHERE name = 'lifeline_policy' ")
    fun clearKeysLifeLinePolicy()

    @Query("SELECT * FROM lifeline_policy WHERE Trim(classification) LIKE :classification AND (:kwh >= lifeline_consumption_from AND :kwh <= lifeline_consumption_to) AND is_active =:active")
    suspend fun getLifeLinePolicy(classification:String,kwh:Double,active:Boolean): LifeLinePolicyEntity?
}