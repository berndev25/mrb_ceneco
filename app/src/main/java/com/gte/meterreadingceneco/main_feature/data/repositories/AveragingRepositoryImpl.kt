package com.gte.meterreadingceneco.main_feature.data.repositories

import android.util.Log
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import com.gte.meterreadingceneco.main_feature.data.local.daos.AveragingDao
import com.gte.meterreadingceneco.main_feature.domain.models.AverageConsumtionResult
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.IAveragingRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.AverageConsumption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class AveragingRepositoryImpl @Inject constructor(
    private val api: BillingApi,
    private val dao: AveragingDao
) : IAveragingRepository {
    override suspend fun fetchAveraging(
        token: String,
        reference: String,
        pageNo: Int,
        pageSize: Int,
        requestTag: String
    ): Flow<ApiResponse<Results>> = flow {

        emit(ApiResponse.Loading())

        try {
            val response = api.fetchAveraging(
                accountId = reference,
                pageNo = pageNo,
                pageSize = pageSize,
                token = "Bearer $token"
            )
            if(response.result_code == ConstantData.API_SUCCESS_CODE) {
                response.records.map { accounts ->
                    dao.insertAveraging(accounts.toAverageEntity())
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
            Log.e("fetchAveraging","HttpException: ${e.message}")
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
            Log.e("fetchAveraging","IOException: ${e.message}")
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
    override suspend fun deleteAllAveraging() {
        dao.deleteAllAveraging()
    }

    override suspend fun clearKeysAveraging() {
        dao.clearKeysAveraging()
    }

    override suspend fun getAveraging(accountId: String): List<AverageConsumption> {
        return dao.getAveraging(accountId).map { it.toAverageConsumption() }
    }

    override suspend fun averageConsumption(accountId: String): List<AverageConsumption> {
        return dao.averageConsumption(accountId).map {
            it.toAverageConsumption()
        }
    }

    override suspend fun averageChecker(consumptionList: List<AverageConsumption>): AverageConsumtionResult {
        if(consumptionList.size == 3) {
            val average = consumptionList.map {
                it.Consumption
            }.sum()/3

            return AverageConsumtionResult(isValid = true, average = average)
        }

        return AverageConsumtionResult(isValid = false, average = 0.0)
    }
}