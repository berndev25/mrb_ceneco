package com.gte.meterreadingceneco.main_feature.data.repositories

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.AccountApi
import com.gte.meterreadingceneco.main_feature.data.AdminApi
import com.gte.meterreadingceneco.main_feature.data.local.daos.UserDao
import com.gte.meterreadingceneco.main_feature.data.local.entity.UserEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.IUserRepository
import com.gte.meterreadingceneco.main_feature.domain.util.CrypDataImpl
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ReaderDevice
import com.gte.meterreadingceneco.main_feature.presentation.data_model.UserModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.Credentials
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val accountApi: AccountApi,
    private val adminApi: AdminApi,
    private val userDao: UserDao,
    private val crypData: CrypDataImpl
) : IUserRepository {

    //region fetchUser
    @SuppressLint("NewApi")
    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun fetchUser(
        userName: String,
        password: String,
        requestTag: String
    ) : Flow<ApiResponse<Results>> = flow  {

        try {
            val credentials = Credentials.basic(userName,password)
            val response = accountApi.loginUser(credentials)
            if(response.Code == "000") {
                userDao.deleteUser()
                val user = response.toUserEntity()
                crypData.encrypt(user)
                userDao.saveUser(user)
                emit(
                    ApiResponse.Success(
                    data = Results(
                        message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                        responseCode = ConstantData.SUCESS_CODE,
                        dataCount = 0,
                        data = null
                    )
                ))
            }else{
                emit(
                    ApiResponse.Error(
                    data = Results(
                        message = response.Description,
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
    //endregion
    override suspend fun fetchReaderDevice(
        token: String,
        userId: String,
        requestTag:String
    ): Flow<ApiResponse<Results>> = flow {

        try {
            val response = adminApi.fetchReader(
                userId = userId,
                pageNo = 1,
                page_size = 1,
                isActive = "1",
                token = "Bearer $token"
            )

            //Log.e("MRB","user repos: $response")
            if(response.result_code == ConstantData.API_SUCCESS_CODE){
                userDao.deleteReader()
                userDao.clearKeysReader()
                response.records.map { userDao.saveReader(it.toReaderEntity()) }
                emit(
                    ApiResponse.Success(
                    data = Results(
                        message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                        responseCode = ConstantData.SUCESS_CODE,
                        dataCount = 0,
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
        }
    }
    override suspend fun logoutUser(token: String): Flow<ApiResponse<Results>> = flow {
        try {

            val response = accountApi.logoutUser(
               credentials = "Bearer $token"
            )

           // Log.e("Logout","logout: $response")
            if(response.Code == "000"){
                userDao.deleteReader()
                userDao.clearKeysReader()
                userDao.deleteUser()
                userDao.clearKeysUser()
                emit(
                    ApiResponse.Success(
                    data = Results(
                        message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                        responseCode = ConstantData.SUCESS_CODE,
                        dataCount = 0,
                        data = null
                    )
                ))
            }else{
                emit(
                    ApiResponse.Error(
                    data = Results(
                        message = response.Description,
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
        }
    }
    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun getUser(): UserModel? {
        val user = userDao.getUser()
        crypData.decrypt(user)
        return user?.toUser()
    }
    override suspend fun updateUser(userEntity: UserEntity) {
        userDao.updateUser(userEntity)
    }
    override suspend fun getReader(): ReaderDevice? {
        return userDao.getReader()?.toReaderData()
    }
}