package com.gte.meterreadingceneco.main_feature.data.repositories

import androidx.lifecycle.LiveData
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import com.gte.meterreadingceneco.main_feature.data.local.daos.FieldRemarksDao
import com.gte.meterreadingceneco.main_feature.data.local.entity.RemarksEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRemarksRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.FieldRemarks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class RemarksRepositoryImpl @Inject constructor(
    private val api: BillingApi,
    private val dao: FieldRemarksDao
): IRemarksRepository {

    override suspend fun fetchRemarks(token:String,pageNo:Int,pageSize:Int,requestTag:String): Flow<ApiResponse<Results>> = flow {

        emit(ApiResponse.Loading())

        try {
            val response = api.fetchFieldRemarks(
                pageNo = pageNo,
                pageSize = pageSize,
                token = "Bearer $token"
            )

            if(response.result_code == ConstantData.API_SUCCESS_CODE) {
                response.records.map { remarks ->
                    dao.insertRemarks(remarks.toEntity())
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

    override suspend fun insertRemarks(remarksModel: RemarksEntity) {
        dao.insertRemarks(remarksModel)
    }

    override suspend fun deleteRemarks() {
        dao.deleteRemarks()
    }

    override suspend fun clearKeysRemarks() {
        dao.clearKeysRemarks()
    }

    override fun remarksListLive(): LiveData<List<RemarksEntity>> {
        return dao.remarksListLive()
    }

    override fun remarks(list: List<FieldRemarks>): ArrayList<String> {
        val remarks = ArrayList<String>()

        if(list.isNotEmpty()){
            remarks.add("No field remarks")
        }
        for(data in list) {
            remarks.add(data.ReasonDesc)
        }

        return remarks
    }
}