package com.gte.meterreadingceneco.main_feature.data.repositories

import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import com.gte.meterreadingceneco.main_feature.data.local.daos.TownDao
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.ITownRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Town
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class TownRepositoryImpl @Inject constructor(
    private val api: BillingApi,
    private val dao: TownDao
): ITownRepository {

    //region fetchTown
    override suspend fun fetchTown(
        token: String,
        pageNo: Int,
        pageSize:Int,
        townCode: String,
        requestTag: String
    ): Flow<ApiResponse<Results>> = flow {

        emit(ApiResponse.Loading())
        try {
            val response = api.fetchTowns(
                pageNo = pageNo,
                pageSize = pageSize,
                townCode = townCode,
                token = "Bearer $token"
            )

            if(response.result_code == ConstantData.API_SUCCESS_CODE) {
                response.records.map { towns ->
                    dao.insertTown(towns.toTownEntity())
                }

                emit(
                    ApiResponse.Success(
                    data = Results(
                        message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                        responseCode = ConstantData.SUCESS_CODE,
                        dataCount = response.records.size,
                        data = null
                    )
                ))
            }else{
                emit(
                    ApiResponse.Error(
                    data = Results(
                        message = response.result_msg,
                        responseCode = ConstantData.INTERNAL_ERROR_CODE,
                        dataCount = 0,
                        data = null
                    )
                ))
            }
        }catch(e: HttpException) {
            emit(
                ApiResponse.Error(
                data = Results(
                    message = e.message.toString(),
                    responseCode = ConstantData.INTERNAL_ERROR_CODE,
                    dataCount = 0,
                    data = null
                )
            ))
        } catch(e: IOException) {
            emit(
                ApiResponse.Error(
                data = Results(
                    message = e.message.toString(),
                    responseCode = ConstantData.INTERNAL_ERROR_CODE,
                    dataCount = 0,
                    data = null
                )
            ))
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
    override suspend fun getTowns(townCode: String): List<Town> {
        return dao.getTowns(townCode).map {
            it.toTownModel()
        }
    }

    override suspend fun deleteTowns() {
        dao.deleteTowns()
    }

    override suspend fun clearKeysTowns() {
        dao.clearKeysTowns()
    }
}