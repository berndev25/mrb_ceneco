package com.gte.meterreadingceneco.main_feature.data.repositories


import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import com.gte.meterreadingceneco.main_feature.data.local.daos.OMRTypeDao
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.IOMRTypeRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.OmrTypeModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class OMRTypeRepositoryImpl @Inject constructor(
    private val api: BillingApi,
    private val dao: OMRTypeDao
): IOMRTypeRepository {
    override suspend fun fetchOMRType(
        token: String,
        requestTag: String
    ): Flow<ApiResponse<Results>> = flow {

        emit(ApiResponse.Loading())

        try {
            val response = api.fetchOmrRequestType(
                token = "Bearer $token"
            )

            if(response.result_code == ConstantData.API_SUCCESS_CODE) {
                response.records.map { omr ->
                    dao.insertOMRRequestType(omr.toOmrEntity())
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

    override fun getOMRRequestType(): List<OmrTypeModel> {
        return dao.getOMRRequestType().map { it.toOmrType() }
    }

    override suspend fun deleteOMRType() {
        dao.deleteOMRType()
    }

    override suspend fun clearKeysOMRType() {
        dao.clearKeysOMRType()
    }
}