package com.gte.meterreadingceneco.main_feature.data.repositories


import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import com.gte.meterreadingceneco.main_feature.data.local.daos.SeniorPolicyDao
import com.gte.meterreadingceneco.main_feature.data.local.entity.PolicyEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.ISeniorPolicyRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.SeniorPolicy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okio.IOException
import retrofit2.HttpException
import java.net.SocketTimeoutException
import javax.inject.Inject

class PolicyRepositoryImpl @Inject constructor(
    private var api: BillingApi,
    private var dao: SeniorPolicyDao
) : ISeniorPolicyRepository {
    override suspend fun fetchSeniorPolicy(token:String,pageNo:Int,pageSize:Int,accClassification: String,requestTag:String)
    : Flow<ApiResponse<Results>> = flow {
        emit(ApiResponse.Loading())
        try {
            val response = api.fetchPolicy(
                pageNo = pageNo,
                pageSize = pageSize,
                accountClassification = accClassification,
                token = "Bearer $token"
            )

            if(response.result_code == ConstantData.API_SUCCESS_CODE) {
                if(response.records.isNotEmpty()){
                    response.records.map { policy ->
                        dao.insertPolicy(policy.toPolicyEntity())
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

    override suspend fun savePolicy(policy: PolicyEntity) {
        dao.insertPolicy(policy)
    }
    override suspend fun deletePolicy() {
        dao.deletePolicy()
    }
    override suspend fun clearKeysPolicy() {
        dao.clearKeysPolicy()
    }
    override suspend fun getSeniorPolicy(subClassification: String): List<SeniorPolicy> {

        return dao.getPolicy(subClassification).map { it.toSeniorPolicy() }
    }

    override suspend fun getPolicyAccClass(accClassification: String): List<SeniorPolicy> {
        return dao.getPolicyAccClass(accClassification).map { it.toSeniorPolicy() }
    }
}