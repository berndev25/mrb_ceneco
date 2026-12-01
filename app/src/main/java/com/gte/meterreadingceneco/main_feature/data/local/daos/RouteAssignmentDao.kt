package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gte.meterreadingceneco.main_feature.data.local.entity.RoutesAssignmentEntity

@Dao
interface RouteAssignmentDao {

    @Insert
    suspend fun insertRoutes(routes: RoutesAssignmentEntity)
    @Query("SELECT * FROM routes_assignment GROUP BY route_code")
    fun getRoutesAssignment():LiveData<List<RoutesAssignmentEntity>>
    @Query("SELECT * FROM routes_assignment GROUP BY town_code")
    fun getRoutesGroupTownCode():List<RoutesAssignmentEntity>

    //@Query("SELECT * FROM routes_assignment GROUP BY route_code")
    @Query("SELECT * FROM routes_assignment WHERE is_download = 0 GROUP BY download_reference")
    fun getRoutes():List<RoutesAssignmentEntity>
    @Query("SELECT * FROM routes_assignment GROUP BY download_reference")
    suspend fun getRouteAssignment():List<RoutesAssignmentEntity>
    @Query("UPDATE routes_assignment SET is_download = 1 WHERE row_id =:rowId")
    suspend fun updateStatus(rowId:Int)

    @Query("SELECT * FROM routes_assignment WHERE is_download = 0 GROUP BY account_classification")
    suspend fun getRoutesAccountClassificationForDownloadPurpose():List<RoutesAssignmentEntity>
    @Query("SELECT * FROM routes_assignment GROUP BY sub_classification")
    fun getRoutesBySubClassification():List<RoutesAssignmentEntity>

    @Query("DELETE FROM routes_assignment")
    fun deleteRoutes()
    @Query("DELETE FROM sqlite_sequence WHERE name = 'routes_assignment' ")
    fun clearKeysRoutes()

    @Query("SELECT * FROM routes_assignment WHERE pID =:id")
    fun getRouteById(id:Int): RoutesAssignmentEntity?
    @Query("SELECT * FROM routes_assignment WHERE reader_id =:readerId")
    fun getRouteByReaderId(readerId:String):List<RoutesAssignmentEntity>

}