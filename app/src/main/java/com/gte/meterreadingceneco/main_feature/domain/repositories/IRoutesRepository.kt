package com.gte.meterreadingceneco.main_feature.domain.repositories
import androidx.lifecycle.LiveData
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.data.local.entity.RoutesAssignmentEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import kotlinx.coroutines.flow.Flow

interface IRoutesRepository {
    suspend fun fetchRoutes(token:String, pageNo:Int,pageSize:Int, readerID:String, deviceID:String,requestTag:String): Flow<ApiResponse<Results>>
    suspend fun updateDownloadStatus(token:String,routeId:Int,requestTag:String): Flow<ApiResponse<Results>>
    suspend fun updateAssignmentRead(token:String,routeId:Int): Flow<ApiResponse<Results>>
    suspend fun updateAssignmentUpload(token: String, routeId: Int): Flow<ApiResponse<Results>>
    fun getLiveRoutes(): LiveData<List<RoutesAssignmentEntity>>
    suspend fun insertRoutes(route: RoutesAssignmentEntity)
    suspend fun deleteRoutes()
    suspend fun clearKeysRoutes()
    suspend fun getRoutesAccountClassificationForDownloadPurpose():List<Routes>
    suspend fun getRoutesBySubClassification():List<Routes>
    suspend fun getRouteById(id:Int): Routes?
    suspend fun getRoutesGroupTownCode():List<Routes>
    suspend fun getRoutes():List<Routes>
    suspend fun getRouteAssignment():List<Routes>
    fun getRoutesAssignment():LiveData<List<RoutesAssignmentEntity>>
    suspend fun getRouteByReaderId(readerId:String):List<Routes>
}