package com.gte.meterreadingceneco.main_feature.data.repositories

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.LiveData
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import com.gte.meterreadingceneco.main_feature.data.local.daos.RateScheduleDao
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesSchedulesEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRateScheduleRepository
import com.gte.meterreadingceneco.main_feature.domain.util.CrypDataImpl
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSchedules
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSegment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class RateScheduleRepositoryImpl @Inject constructor(
    private val rateScheduleDao: RateScheduleDao,
    private val api: BillingApi,
    private val crypData: CrypDataImpl
) : IRateScheduleRepository {
    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun fetchRateSchedule(
        token: String,
        pageNo: Int,
        pageSize: Int,
        accountClassification: String,
        billMonth: String,
        requestTag: String
    ): Flow<ApiResponse<Results>> = flow {

        emit(ApiResponse.Loading())

        try {
            val response = api.fetchRateSchedule(
                pageNo = pageNo,
                pageSize = pageSize,
                billMonth = billMonth,
                rateStatus = "ACTIVE",
                token = "Bearer $token"
            )

            if (response.result_code == ConstantData.API_SUCCESS_CODE) {
                response.records.map { item ->
                    val rateSched = item.toRateScheduleEntity()
                    crypData.encrypt(rateSched)
                    rateScheduleDao.insertRateSchedule(rateSched)
                }

                emit(
                    ApiResponse.Success(
                        data = Results(
                            message = response.result_msg,
                            responseCode = ConstantData.API_SUCCESS_CODE.toString(),
                            dataCount = response.records.size,
                            data = response.records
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
                )
            )
        }
    }

    override suspend fun insertRateSchedule(model: RatesSchedulesEntity) {
        rateScheduleDao.insertRateSchedule(model)
    }

    override fun deleteRateSchedule() {
        rateScheduleDao.deleteRateSchedule()
    }

    override fun clearKeysRateSchedule() {
        rateScheduleDao.clearKeysRateSchedule()
    }

    override fun getRateScheduleLiveData(): LiveData<List<RatesSchedulesEntity>> {
        return rateScheduleDao.getRateScheduleLiveData()
    }


    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun getRateSchedule(
        rateCode: String,
        accountClassification: String
    ): List<RateSchedules> {
        return rateScheduleDao.getRateSchedule(rateCode, accountClassification).map {
            val r = it
            crypData.decrypt(r)
            r.toRateSchedule()
        }
    }

    override fun getRateScheduleSegment(
        rateCode: String,
        accountClassification: String
    ): List<RateSegment> {
        return rateScheduleDao.getRateSegment(rateCode, accountClassification)
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun rateComponentSubjectToExport(
        rateCode: String,
        accountClassification: String
    ): List<RateSchedules> {
        return rateScheduleDao.rateComponentSubjectToExport(rateCode, accountClassification)
            .map {
                crypData.decrypt(it)
                it.toRateSchedule()
            }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun getRateScheduleGroupByAccClassification(): List<RateSchedules> {
        return rateScheduleDao.getRateScheduleGroupByAccClassification().map {
            crypData.decrypt(it)
            it.toRateSchedule()
        }
    }
}
