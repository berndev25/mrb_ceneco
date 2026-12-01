package com.gte.meterreadingceneco.main_feature.data.repositories


import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import com.gte.meterreadingceneco.main_feature.data.local.daos.RateSegmentDao
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRateSegmentRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSegmentModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class RateSegmentRepositoryImpl @Inject constructor(
    private val api: BillingApi,
    private val dao: RateSegmentDao
): IRateSegmentRepository {


    override suspend fun fetchRateSegment(token:String,requestTag:String): Flow<ApiResponse<Results>> = flow {

        emit(ApiResponse.Loading())

        try {
            val response = api.fetchRateSegment(
                token = "Bearer $token"
            )

            if(response.result_code == ConstantData.API_SUCCESS_CODE) {
                response.records.map { segment ->
                    dao.insertSegment(segment.toRateSegmentEntity())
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

    override suspend fun getSegment(): List<RateSegmentModel> {
        return dao.getSegment().map {
            it.toRateSegmentModel()
        }
    }

    override suspend fun deleteSegment() {
        dao.deleteSegment()
    }

    override suspend fun clearKeysSegment() {
        dao.clearKeysSegment()
    }
}