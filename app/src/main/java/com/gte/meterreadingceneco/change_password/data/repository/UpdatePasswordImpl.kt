package com.gte.meterreadingceneco.change_password.data.repository

import com.gte.meterreadingceneco.change_password.domain.model.UpdatePasswordModel
import com.gte.meterreadingceneco.change_password.domain.repository.IUpdatePassword
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class UpdatePasswordImpl @Inject constructor(
    private val api: com.gte.meterreadingceneco.main_feature.data.AccountApi
): IUpdatePassword
{
    override suspend fun updatePassword(
        token: String,
        userId: String,
        data: UpdatePasswordModel
    ): Flow<ApiResponse<Results>> = flow {
        try {
            val response = api.updatePassword(
                targetUserId = userId,
                token = "Bearer $token",
                passwordData = data
            )

            if (response.Code == "000") {
                emit(
                    ApiResponse.Success(
                        data = Results(
                            message = response.Description,
                            responseCode = ConstantData.SUCESS_CODE,
                            dataCount = 1,
                            data = null
                        )
                    )
                )
            } else {
                emit(
                    ApiResponse.Success(
                        data = Results(
                            message = response.Description,
                            responseCode = ConstantData.SUCESS_CODE,
                            dataCount = 1,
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