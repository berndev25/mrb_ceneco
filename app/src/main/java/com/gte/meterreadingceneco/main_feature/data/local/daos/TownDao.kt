package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gte.meterreadingceneco.main_feature.data.local.entity.TownEntity


@Dao
interface TownDao {

    @Insert
    suspend fun insertTown(town: TownEntity)

    @Query("SELECT * FROM towns WHERE town_code =:townCode")
    suspend fun getTowns(townCode:String):List<TownEntity>

    @Query("DELETE FROM towns")
    fun deleteTowns()

    @Query("DELETE FROM sqlite_sequence WHERE name = 'towns' ")
    fun clearKeysTowns()
}