package com.gte.meterreadingceneco.main_feature.presentation.viewmodels.user

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.repositories.IUserRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ReaderDevice
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ResponseState
import com.gte.meterreadingceneco.main_feature.presentation.data_model.UserModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: IUserRepository
) : ViewModel() {

    //version dagger
    val apiStateProgress = MutableLiveData<ResponseState>()
    val apiStateProgressReader = MutableLiveData<ResponseState>()
    val apiStateLogout = MutableLiveData<ResponseState>()

    var userData: UserModel? = null

    suspend fun getUser(): UserModel? = userRepository.getUser()
    suspend fun getReader(): ReaderDevice? = userRepository.getReader()

    //region userLogin
    fun userLogin(userName: String, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.fetchUser(
                userName = userName,
                password = password,
                requestTag = "login"
            ).map { results ->
                when (results) {
                    is ApiResponse.Success -> {
                        apiStateProgress.postValue(
                            ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                statusCode = ConstantData.SUCESS_CODE,
                                isFinish = true,
                                action = "login"
                            )
                        )
                    }
                    is ApiResponse.Error -> {
                        apiStateProgress.postValue(
                            ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.ERROR,
                                message = results.data?.message
                                    ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                                statusCode = ConstantData.INTERNAL_ERROR_CODE,
                                isFinish = true,
                                action = "login"
                            )
                        )
                    }
                    else -> {

                    }
                }
            }.launchIn(this)
        }
    }
    //endregion

    //region FETCH READER
    fun fetchReaderDevice(userData: UserModel?) {
        userData?.let {
            viewModelScope.launch {
                userRepository.fetchReaderDevice(
                    token = it.Token,
                    userId = it.UserId,
                    requestTag = "fetchReader"
                ).map { results ->
                    when (results) {
                        is ApiResponse.Success -> {
                            apiStateProgressReader.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                    message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                    statusCode = ConstantData.SUCESS_CODE,
                                    isFinish = true,
                                    action = "fetchReader"
                                )
                            )
                        }
                        is ApiResponse.Error -> {
                            apiStateProgressReader.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.ERROR,
                                    message = results.data?.message
                                        ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                                    statusCode = results.data?.responseCode
                                        ?: ConstantData.INTERNAL_ERROR_CODE,
                                    isFinish = true,
                                    action = "fetchReader"
                                )
                            )
                        }
                        else -> {

                        }
                    }
                }.launchIn(this)
            }
        } ?: kotlin.run {
            apiStateProgressReader.postValue(
                ResponseState(
                    statusState = EnumClass.RESPONSE_STATUS.ERROR,
                    message = "Sorry, cannot authenticate you.",
                    statusCode = ConstantData.INTERNAL_ERROR_CODE,
                    isFinish = true,
                    action = "fetchReader"
                )
            )
        }
    }
    //endregion
    fun logoutUser(token: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.logoutUser(
                token = token
            ).map { results ->
                when (results) {
                    is ApiResponse.Success -> {
                        apiStateLogout.postValue(
                            ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                statusCode = ConstantData.SUCESS_CODE,
                                isFinish = true,
                                action = "logoutUser"
                            )
                        )
                    }
                    is ApiResponse.Error -> {
                        apiStateLogout.postValue(
                            ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.ERROR,
                                message = results.data?.message
                                    ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                                statusCode = results.data?.responseCode
                                    ?: ConstantData.INTERNAL_ERROR_CODE,
                                isFinish = true,
                                action = "logoutUser"
                            )
                        )
                    }
                    else -> {

                    }
                }
            }.launchIn(this)
        }
    }
    //region LOGOUT
    //endregion
}