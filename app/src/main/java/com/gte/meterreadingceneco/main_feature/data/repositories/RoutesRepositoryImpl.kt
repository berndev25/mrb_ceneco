package com.gte.meterreadingceneco.main_feature.data.repositories

import androidx.lifecycle.LiveData
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import com.gte.meterreadingceneco.main_feature.data.local.daos.RouteAssignmentDao
import com.gte.meterreadingceneco.main_feature.data.local.entity.RoutesAssignmentEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRoutesRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class RoutesRepositoryImpl @Inject constructor(
    private val api: BillingApi,
    private val dao: RouteAssignmentDao
) : IRoutesRepository {

    //region fetchRoutes
    override suspend fun fetchRoutes(
        token: String,
        pageNo: Int,
        pageSize: Int,
        readerID: String,
        deviceID: String,
        requestTag: String
    ): Flow<ApiResponse<Results>> = flow {

        emit(ApiResponse.Loading())

        try {
            val response = api.fetchRoutes(
                deviceID = deviceID,
                readerID = readerID,
                pageNo = pageNo,
                pageSize = pageSize,
                token = "Bearer $token"
            )

            if (response.result_code == ConstantData.API_SUCCESS_CODE) {
                response.records.map { route ->
                    if(route.IsDownload == 0) {
                        dao.insertRoutes(route.toRoutesEntity())
                    }
                }

                emit(
                    ApiResponse.Success(
                        data = Results(
                            message = response.result_msg,
                            responseCode = ConstantData.SUCESS_CODE,
                            dataCount = 0,
                            data = response.records.filter {
                                it.IsDownload == 0
                            }
                        )
                    )
                )
            }
            else if(response.result_msg.contains("Missing/Invalid token")){
                //no updating actions
                emit(
                    ApiResponse.Error(
                        data = Results(
                            message = response.result_msg,
                            responseCode = ConstantData.UNAUTHORIZE_CODE,
                            dataCount = 0,
                            data = null
                        )
                    )
                )
            }
            else {
                emit(
                    ApiResponse.Error(
                        data = Results(
                            message = response.result_msg,
                            responseCode = ConstantData.INTERNAL_ERROR_CODE,
                            dataCount = 0,
                            data = null
                        )
                    )
                )
            }
        } catch (e: HttpException) {
            val httpCode = if (e.code() == 401) {
                ConstantData.UNAUTHORIZE_CODE
            }else{
                ConstantData.INTERNAL_ERROR_CODE
            }
            emit(
                ApiResponse.Error(
                    data = Results(
                        message = e.message.toString(),
                        responseCode = httpCode,
                        dataCount = 0,
                        data = null
                    )
                )
            )
        } catch (e: IOException) {
            emit(
                ApiResponse.Error(
                    data = Results(
                        message = e.message.toString(),
                        responseCode = ConstantData.INTERNAL_ERROR_CODE,
                        dataCount = 0,
                        data = null
                    )
                )
            )
        } catch (e: SocketTimeoutException) {
            emit(
                ApiResponse.Error(
                    data = Results(
                        message = e.message.toString(),
                        responseCode = ConstantData.INTERNAL_ERROR_CODE,
                        dataCount = 0,
                        data = null
                    )
                ))
        }

    }
    //endregion

    //region updateDownloadStatus
    override suspend fun updateDownloadStatus(
        token: String,
        routeId: Int,
        requestTag: String
    ): Flow<ApiResponse<Results>> = flow {

            try {
                val response = api.updateDownloadStatus(
                    routeId = routeId,
                    token = "Bearer $token"
                )

                if (response.result_code == ConstantData.API_SUCCESS_CODE) {
                    dao.updateStatus(routeId)
                    emit(
                        ApiResponse.Success(
                            data = Results(
                                message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                responseCode = ConstantData.SUCESS_CODE,
                                dataCount = 0,
                                data = null
                            )
                        )
                    )
                } else {
                    emit(
                        ApiResponse.Error(
                            data = Results(
                                message = response.result_msg,
                                responseCode = ConstantData.INTERNAL_ERROR_CODE,
                                dataCount = 0,
                                data = null
                            )
                        )
                    )
                }
            }catch (e: HttpException) {
                emit(
                    ApiResponse.Error(
                        data = Results(
                            message = e.message.toString(),
                            responseCode = ConstantData.INTERNAL_ERROR_CODE,
                            dataCount = 0,
                            data = null
                        )
                    )
                )
            } catch (e: IOException) {
                emit(
                    ApiResponse.Error(
                        data = Results(
                            message = e.message.toString(),
                            responseCode = ConstantData.INTERNAL_ERROR_CODE,
                            dataCount = 0,
                            data = null
                        )
                    )
                )
            }catch (e: SocketTimeoutException) {
                emit(
                    ApiResponse.Error(
                        data = Results(
                            message = e.message.toString(),
                            responseCode = ConstantData.INTERNAL_ERROR_CODE,
                            dataCount = 0,
                            data = null
                        )
                    ))
            }

    }

    //endregion

    //region UPDATE ASSIGNMENT READ
    override suspend fun updateAssignmentRead(
        token: String,
        routeId: Int
    ): Flow<ApiResponse<Results>> = flow {
        try {
            val response = api.updateAssignmentRead(
                routeId = routeId,
                token = "Bearer $token"
            )
           // Log.e("MRB","routeId: $routeId")
           // Log.e("MRB","toekn: $token")

            if (response.result_code == ConstantData.API_SUCCESS_CODE) {
                emit(
                    ApiResponse.Success(
                        data = Results(
                            message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                            responseCode = ConstantData.SUCESS_CODE,
                            dataCount = 0,
                            data = null
                        )
                    )
                )
            } else {
                emit(
                    ApiResponse.Error(
                        data = Results(
                            message = response.result_msg,
                            responseCode = ConstantData.INTERNAL_ERROR_CODE,
                            dataCount = 0,
                            data = null
                        )
                    )
                )
            }
        }catch (e: HttpException) {
            emit(
                ApiResponse.Error(
                    data = Results(
                        message = e.message.toString(),
                        responseCode = ConstantData.INTERNAL_ERROR_CODE,
                        dataCount = 0,
                        data = null
                    )
                )
            )
        } catch (e: IOException) {
            emit(
                ApiResponse.Error(
                    data = Results(
                        message = e.message.toString(),
                        responseCode = ConstantData.INTERNAL_ERROR_CODE,
                        dataCount = 0,
                        data = null
                    )
                )
            )
        } catch (e: SocketTimeoutException) {
            emit(
                ApiResponse.Error(
                    data = Results(
                        message = e.message.toString(),
                        responseCode = ConstantData.INTERNAL_ERROR_CODE,
                        dataCount = 0,
                        data = null
                    )
                ))
        }
    }
    //endregion

    //region UPDATE ASSIGNMENT UPLOAD
    override suspend fun updateAssignmentUpload(
        token: String,
        routeId: Int
    ): Flow<ApiResponse<Results>> = flow {
        try {
            val response = api.updateAssignmentUpload(
                routeId = routeId,
                token = "Bearer $token"
            )

            if (response.result_code == ConstantData.API_SUCCESS_CODE) {
                dao.updateStatus(routeId)
                emit(
                    ApiResponse.Success(
                        data = Results(
                            message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                            responseCode = ConstantData.SUCESS_CODE,
                            dataCount = 0,
                            data = null
                        )
                    )
                )
            } else {
                emit(
                    ApiResponse.Error(
                        data = Results(
                            message = response.result_msg,
                            responseCode = ConstantData.INTERNAL_ERROR_CODE,
                            dataCount = 0,
                            data = null
                        )
                    )
                )
            }
        }catch (e: HttpException) {
            emit(
                ApiResponse.Error(
                    data = Results(
                        message = e.message.toString(),
                        responseCode = ConstantData.INTERNAL_ERROR_CODE,
                        dataCount = 0,
                        data = null
                    )
                )
            )
        } catch (e: IOException) {
            emit(
                ApiResponse.Error(
                    data = Results(
                        message = e.message.toString(),
                        responseCode = ConstantData.INTERNAL_ERROR_CODE,
                        dataCount = 0,
                        data = null
                    )
                )
            )
        } catch (e: SocketTimeoutException) {
            emit(
                ApiResponse.Error(
                    data = Results(
                        message = e.message.toString(),
                        responseCode = ConstantData.INTERNAL_ERROR_CODE,
                        dataCount = 0,
                        data = null
                    )
                ))
        }
    }
    //endregion
    override fun getLiveRoutes(): LiveData<List<RoutesAssignmentEntity>> {
        return dao.getRoutesAssignment()
    }

    override suspend fun insertRoutes(route: RoutesAssignmentEntity) {
        dao.insertRoutes(route)
    }

    override suspend fun deleteRoutes() {
        dao.deleteRoutes()
    }

    override suspend fun clearKeysRoutes() {
        dao.clearKeysRoutes()
    }
    override suspend fun getRoutesAccountClassificationForDownloadPurpose(): List<Routes> {
        return dao.getRoutesAccountClassificationForDownloadPurpose().map { it.toRoutesData() }
    }

    override suspend fun getRoutesBySubClassification(): List<Routes> {
        return dao.getRoutesBySubClassification().map { it.toRoutesData() }
    }

    override suspend fun getRouteById(id: Int): Routes? {
        return dao.getRouteById(id)?.toRoutesData()
    }

    override suspend fun getRoutesGroupTownCode(): List<Routes> {
        return dao.getRoutesGroupTownCode().map { it.toRoutesData() }
    }

    override suspend fun getRoutes(): List<Routes> {
        return dao.getRoutes().map { it.toRoutesData() }
    }

    override fun getRoutesAssignment(): LiveData<List<RoutesAssignmentEntity>> {
        return dao.getRoutesAssignment()
    }

    override suspend fun getRouteByReaderId(readerId: String): List<Routes> {
        return dao.getRouteByReaderId(readerId).map { it.toRoutesData() }
    }

    override suspend fun getRouteAssignment(): List<Routes> {
        return dao.getRouteAssignment().map { it.toRoutesData() }
    }
}