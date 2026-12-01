package com.gte.meterreadingceneco.main_feature.data.repositories

import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import com.gte.meterreadingceneco.main_feature.data.local.daos.LifeLinePolicyDao
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.ILifeLinePolicyRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.LifeLineModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class LifeLinePolicyRepositoryImpl @Inject constructor(
    private val api: BillingApi,
    private val dao: LifeLinePolicyDao
): ILifeLinePolicyRepository {
    override suspend fun fetchLifeLinePolicy(
        token: String,
        pageNo: Int,
        pageSize:Int,
        accountClassification: String,
        requestTag: String
    ): Flow<ApiResponse<Results>> = flow {

        try {
            val response = api.fetchLifeLifePolicy(
                pageNo = pageNo,
                pageSize = pageSize,
                isActive = "1",
                accountClassification = accountClassification,
                token = "Bearer $token"
            )


            if(response.result_code == ConstantData.API_SUCCESS_CODE) {
                if(response.records.isNotEmpty()){
                    response.records.map { policy ->
                        dao.insertLifeLine(policy.toLifeLineEntity())
                    }
                }
                emit(
                    ApiResponse.Success(
                        data = Results(
                            message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                            responseCode = ConstantData.SUCESS_CODE,
                            dataCount = response.records.size,
                            data = null
                        )
                    )
                )
            }else{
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
        }catch(e: HttpException) {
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
                )
            )
        }
    }

    override suspend fun deleteLifeLinePolicy() {
        dao.deleteLifeLinePolicy()
    }

    override suspend fun clearKeysLifeLinePolicy() {
        dao.clearKeysLifeLinePolicy()
    }

    override suspend fun getLifeLinePolicy(classification: String, kwh: Double): LifeLineModel? {
        return dao.getLifeLinePolicy(classification,kwh,true)?.toLifeLineModel()
    }

}