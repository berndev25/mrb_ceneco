package com.gte.meterreadingceneco.tax_2306_2307.data.repository

import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.tax_2306_2307.data.local.TaxComponentDao
import com.gte.meterreadingceneco.tax_2306_2307.domain.repository.IRemoteTaxComponentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class RemoteTaxComponentRepositoryImpl @Inject constructor(
    private val api: BillingApi,
    private val dao: TaxComponentDao
) : IRemoteTaxComponentRepository {
    override suspend fun fetchTaxComponent(
        token: String,
        pageNo: Int,
        pageSize: Int
    ): Flow<ApiResponse<Results>> = flow {
        emit(ApiResponse.Loading())
        try {
            val response = api.fetchTaxComponent(
                token = "Bearer $token",
                pageNo = 1,
                pageSize = 100
            )

            if (response.result_code == ConstantData.API_SUCCESS_CODE) {
                dao.deleteTaxComponent()
                dao.clearKeys()
                response.records.map { tax ->
                    dao.insertTaxComponent(tax.toEntity())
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
                ))
        }
    }
}