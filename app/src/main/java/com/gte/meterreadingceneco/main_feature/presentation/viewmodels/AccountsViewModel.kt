package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.*
import com.google.gson.Gson
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.data.local.entity.AccountsEntity
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadNotFound
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadReadingModel
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.IAccountsRepository
import com.gte.meterreadingceneco.main_feature.domain.util.CrypDataImpl
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ResponseState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountsViewModel @Inject constructor(
    private val repository: IAccountsRepository,
    private val crypData: CrypDataImpl
) : ViewModel() {

    val TAG = "AccountsViewModel"
    var accounts: List<AccountsEntity> = emptyList()
    var pageSizeDownloaded: Int = 0
    var uploadCount:Int = 0
    var accountIndex:Int = 0

    //version dagger
    var apiStateProgress = MutableLiveData<ResponseState>()
    var apiUploadState = MutableLiveData<ResponseState>()
    var accountState = MutableLiveData<Results>()
    var routesAssignment: Int = 0
    var accountPerRouteDownload: Int = 0

    fun clearAccountsTable() {
        resetCount()
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteAllAccounts()
            repository.clearKeysAccounts()
        }
    }

    private fun resetCount() {
        try {
            routesAssignment = 0
            pageSizeDownloaded = 0
            accountPerRouteDownload = 0
            apiStateProgress.value = ResponseState(
                statusState = EnumClass.RESPONSE_STATUS.RESET,
                message = "",
                statusCode = "",
                isFinish = false,
                action = ""
            )
        }catch (e:IllegalStateException){
            e.printStackTrace()
        }
    }

    suspend fun getAccountList(): List<AccountsEntity> {
        return repository.getAccountList()
    }
    fun getAccountList(readStatus:String,routeId:String): LiveData<List<AccountsEntity>> =
        repository.getAccountList(readStatus, routeId)
    fun getUnreadAccountList(routeId: String): LiveData<List<AccountsEntity>> =
        repository.getUnreadAccountList(routeId)
    fun getAccountListOfVerificationAndNotFound(notFound:String,verificationStatus:String,routeId:String): LiveData<List<AccountsEntity>>
    = repository.getAccountListOfVerificationAndNotFound(notFound, verificationStatus, routeId)
    fun getUploadedAccountList(routeId: String): LiveData<List<AccountsEntity>> =
        repository.getUploadedAccountList(routeId)
    suspend fun searchUnreadAccount(routeId:String,sequenceNo:Int): Account? = repository.searchUnreadAccount(routeId,sequenceNo)
    //suspend fun searchUnreadAccount(routeCode:String,text:String):List<Account> = repository.searchUnreadAccount(routeCode,text)
    suspend fun searchUsingSerialAndAccountId(text:String): Account? = repository.searchUsingSerialAndAccountId(text)
    suspend fun searchUsingSerialAndAccountId(routeCode:String,text:String): Account? = repository.searchUsingSerialAndAccountId(routeCode,text)
    fun getAllUploadedAccounts():List<Account> = repository.getAllUploadedAccounts()
    private var searchJob: Job? = null
    fun searchAccount(routeCode:String,text:String,readStatus:String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch(Dispatchers.IO) {
            delay(200L)
            val list = repository.searchAccount(routeCode,text, readStatus)
            accountState.postValue(
                Results(
                    message = "",
                    responseCode = "000",
                    dataCount = 0,
                    data = list
                )
            )
        }
    }
    suspend fun updateAccount(data: AccountsEntity) = repository.updateAccount(data)
    @RequiresApi(Build.VERSION_CODES.M)
    suspend fun accountsToUpload():List<Account> = repository.accountsToUpload().map {
        val acc = it
        crypData.decrypt(acc)
        acc.toAccount()
    }

    fun getAccounts():LiveData<List<AccountsEntity>> = repository.getLiveAccounts()

    //region DOWNLOAD ACCOUNTS
    fun downloadAccounts(token: String, reference: String,routeId:Int, pageNo: Int) {
        viewModelScope.launch {
            repository.fetchAccounts(
                token = token,
                reference = reference,
                routeId = routeId,
                pageNo = pageNo,
                page_size = 10,
                requestTag = "downloadAccounts"
            ).map { result ->
                when (result) {
                    is ApiResponse.Success -> {
                        val dataSize = result.data?.dataCount ?: 0
                        pageSizeDownloaded += dataSize
                        if (dataSize >= 10) {
                            viewModelScope.launch(Dispatchers.Main) {
                                apiStateProgress.value = ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                    message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                    statusCode = ConstantData.SUCESS_CODE,
                                    isFinish = false,
                                    action = "downloadAccounts"
                                )
                            }
                            downloadAccounts(
                                token, reference,routeId, pageNo + 1
                            )
                        } else {
                            accountPerRouteDownload+=1
                            viewModelScope.launch(Dispatchers.Main) {
                                apiStateProgress.value = ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                    message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                    statusCode = ConstantData.SUCESS_CODE,
                                    isFinish = true,
                                    action = "downloadAccounts"
                                )
                            }
                        }
                    }

                    is ApiResponse.Error -> {
                        viewModelScope.launch(Dispatchers.Main) {
                            apiStateProgress.value = ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.ERROR,
                                message = result.data?.message
                                    ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                                statusCode = result.data?.responseCode
                                    ?: ConstantData.INTERNAL_ERROR_CODE,
                                isFinish = false,
                                action = "downloadAccounts"
                            )
                        }
                    }

                    else -> {

                    }
                }
            }.launchIn(this)
        }
    }
    //endregion

    //region UPLOAD READING
    fun upLoadReading(
        token: String,
        data: UploadReadingModel,
        readingStatus: EnumClass.AccountEnumStatus
    )
    {
        //Log.e("Upload","token: $token")
        //Log.e("Upload","body: ${Gson().toJson(data)}")
        viewModelScope.launch(Dispatchers.IO) {
            repository.uploadReading(
                token = token,
                data = data,
                readingStatus = readingStatus
            ).map { results ->

                when(results) {
                    is ApiResponse.Success -> {
                        uploadCount += results.data?.dataCount ?: 0
                        viewModelScope.launch(Dispatchers.Main) {
                            apiUploadState.value = ResponseState(
                                statusCode = results.data?.responseCode ?: ConstantData.SUCESS_CODE,
                                message = results.data?.message ?: ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                isFinish = true,
                                action = "upLoadReading",
                                statusState = EnumClass.RESPONSE_STATUS.SUCCESS
                            )
                        }
                    }

                    is ApiResponse.Error -> {
                        viewModelScope.launch(Dispatchers.Main) {
                            if(results.data?.responseCode == ConstantData.UNAUTHORIZE_CODE) {
                                apiUploadState.value = ResponseState(
                                    statusCode = ConstantData.UNAUTHORIZE_CODE,
                                    message = "",
                                    isFinish = true,
                                    action = "upLoadReading",
                                    statusState = EnumClass.RESPONSE_STATUS.ERROR
                                )
                            }else{
                                apiUploadState.value = ResponseState(
                                    statusCode = results.data?.responseCode ?: ConstantData.SUCESS_CODE,
                                    message = results.data?.message ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                                    isFinish = true,
                                    action = "upLoadReading",
                                    statusState = EnumClass.RESPONSE_STATUS.ERROR
                                )
                            }
                        }
                    }
                    else -> {

                    }
                }
            }.launchIn(this)
        }
    }
    //endregion

    //region UPLOAD NOT FOUND
    fun uploadNotFound(token: String, data: UploadNotFound) {
        viewModelScope.launch {
            repository.uploadNotFoundReading(
                token = token,
                data = data
            ).map { results ->

                when (results) {
                    is ApiResponse.Success -> {
                        uploadCount += results.data?.dataCount ?: 1
                        viewModelScope.launch(Dispatchers.Main) {
                            apiUploadState.value = ResponseState(
                                statusCode = results.data?.responseCode ?: ConstantData.SUCESS_CODE,
                                message = results.data?.message
                                    ?: ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                isFinish = true,
                                action = "upLoadReading",
                                statusState = EnumClass.RESPONSE_STATUS.SUCCESS
                            )
                        }
                    }

                    is ApiResponse.Error -> {
                        viewModelScope.launch(Dispatchers.Main) {
                            apiUploadState.value = ResponseState(
                                statusCode = results.data?.responseCode ?: ConstantData.SUCESS_CODE,
                                message = results.data?.message
                                    ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                                isFinish = true,
                                action = "upLoadReading",
                                statusState = EnumClass.RESPONSE_STATUS.ERROR
                            )
                        }
                    }
                    else -> {

                    }
                }
            }.launchIn(this)
        }
    }
    //endregion
}