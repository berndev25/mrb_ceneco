package com.gte.meterreadingceneco.main_feature.data.repositories

import androidx.lifecycle.LiveData
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import com.gte.meterreadingceneco.main_feature.data.local.daos.FoundMetersDao
import com.gte.meterreadingceneco.main_feature.data.local.entity.FoundMetersEntity
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadFoundModel
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.IFoundRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class FoundRepositoryImpl @Inject constructor(
    private val api: BillingApi,
    private val foundMeterDao: FoundMetersDao
) : IFoundRepository {

    override suspend fun insertReading(reading: FoundMetersEntity) =
        foundMeterDao.insertAccounts(reading)

    override fun getFoundMeters(): LiveData<List<FoundMetersEntity>> =
        foundMeterDao.getAccountList()

    override suspend fun getFoundMetersCount(): Int {
        return foundMeterDao.getNumberOfFoundMeters()
    }

    override suspend fun updateUploadStatus(meterSerial: String) =
        foundMeterDao.updateUploadStatus(meterSerial)

    override fun deleteFoundMeter() = foundMeterDao.deleteFoundMeter()
    override fun clearKeys() = foundMeterDao.clearKeys()

    override suspend fun uploadFoundMeters(
        data: UploadFoundModel,
        token: String
    ): Flow<ApiResponse<Results>> = flow {

        try {
            val response = api.uploadFoundReading(
                token = "Bearer $token",
                readingData = data
            )

            if (response.result_code == ConstantData.API_SUCCESS_CODE) {
                foundMeterDao.updateUploadStatus(data.MeterSerialNo)
                emit(
                    ApiResponse.Success(
                        data = Results(
                            message = response.result_msg,
                            responseCode = ConstantData.SUCESS_CODE,
                            dataCount = 1,
                            data = null
                        )
                    )
                )
            } else {
                if (response.result_msg == "Record already exist." || response.result_msg == "Invalid computed value for Consumption.") {
                    foundMeterDao.updateUploadStatus(data.MeterSerialNo)
                    emit(
                        ApiResponse.Success(
                            data = Results(
                                message = response.result_msg,
                                responseCode = ConstantData.SUCESS_CODE,
                                dataCount = 1,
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
            }
        } catch (e: HttpException) {
            val httpCode = if (e.code() == 401) {
                ConstantData.UNAUTHORIZE_CODE
            } else {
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
}