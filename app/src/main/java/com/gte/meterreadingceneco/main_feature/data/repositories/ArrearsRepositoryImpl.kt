package com.gte.meterreadingceneco.main_feature.data.repositories

import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import com.gte.meterreadingceneco.main_feature.data.local.daos.ArrearsDao
import com.gte.meterreadingceneco.main_feature.data.local.entity.ArrearsEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.IArrearsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class ArrearsRepositoryImpl @Inject constructor(
    private val api: BillingApi,
    private val dao: ArrearsDao
): IArrearsRepository {
    override suspend fun fetchArrears(
        token: String,
        accountId: String,
        pageNo: Int,
        pageSize:Int,
        txnStatus:String,
        requestTag: String
    ) : Flow<ApiResponse<Results>> = flow {

        emit(ApiResponse.Loading())
        try {
            val response = api.fetchArrears(
                accountId = accountId,
                pageNo = pageNo,
                pageSize = pageSize,
                txnStatus = txnStatus,
                token = "Bearer $token"
            )

            if(response.result_code == ConstantData.API_SUCCESS_CODE) {
                response.records.map { arrear ->
                    dao.insertArrears(arrear.toArrearsEntity())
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

    override suspend fun insertArrears(data: ArrearsEntity) {
        dao.insertArrears(data)
    }

    override suspend fun getArrears(accountId: String): List<ArrearsEntity> {
        return dao.getArrears(accountId)
    }

    override suspend fun deleteAllArrears() {
        dao.deleteAllArrears()
    }

    override suspend fun clearKeysArrears() {
        dao.clearKeysArrears()
    }

}