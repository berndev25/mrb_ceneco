package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import androidx.lifecycle.*
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.data.local.entity.RoutesAssignmentEntity
import com.gte.meterreadingceneco.main_feature.data.local.entity.RoutesRecord
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRoutesRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ResponseState
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoutesViewModel @Inject constructor(
    private val repository: IRoutesRepository
    ) : ViewModel()
{
    val TAG = "RoutesViewModel"
    var overAllDownloadContent:Int = 13
    var numberOfCompleted: Int = 0
    var downloadObserver = MutableLiveData<Boolean>()
    //total of accounts assignment
    var totalAccounts:Int = 0
    var downloadStarted:Boolean = false

    // make user token be ready
    //this was update from downloadAccountsObserver
    var canDownload:Boolean = false
    var assignmentDownloadComplete:Int = 0
    var isFirstDownloadAssignment: Boolean = true
    var routeAssignment: Routes? = null
    // MARK : CALL THIS METHOD ONLY IN DOWNLOAD FRAGMENT
    var routesAssignment: List<Routes> = emptyList()
    var routesByAccountClassification: List<Routes> = emptyList()
    var isStartObserving = false
    // version dagger
    var apiStateProgress = MutableLiveData<ResponseState>()
    var apiStateAssignmentReadProgress = MutableLiveData<ResponseState>()
    var apiStateAssignmentUploadStatusProgress = MutableLiveData<ResponseState>()

    suspend fun getRoutes():List<Routes> {
        return repository.getRoutes()
    }

    suspend fun getRouteAssignment():List<Routes> {
        return repository.getRouteAssignment()
    }
    suspend fun getRouteById(id:Int): Routes? = repository.getRouteById(id)
    fun getRoutesAssignment():LiveData<List<RoutesAssignmentEntity>> = repository.getRoutesAssignment()
    suspend fun getRoutesGroupTownCode():List<Routes> = repository.getRoutesGroupTownCode()
    suspend fun getRouteByReaderId(readerId: String): List<Routes> = repository.getRouteByReaderId(readerId)
    fun clearTable() {
       resetCount()
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteRoutes()
            repository.clearKeysRoutes()
        }
    }
    private fun resetCount() {
        assignmentDownloadComplete = 0
        numberOfCompleted = 0
        totalAccounts = 0
        canDownload = true
        downloadStarted = false
        try {
            apiStateProgress.value = ResponseState(
                statusState = EnumClass.RESPONSE_STATUS.ERROR,
                message = "",
                statusCode = "",
                isFinish = false,
                action = ""
            )
        }catch (e:IllegalStateException){
            e.printStackTrace()
        }
    }

    //region downloadRoutes
    fun downloadRoutes(token:String,pageNo:Int,readerID:String,deviceID:String) {
        viewModelScope.launch(Dispatchers.IO){
            repository.fetchRoutes(
                token = token,
                pageNo = pageNo,
                pageSize = 10,
                readerID = readerID,
                deviceID = deviceID,
                "fetchRoutes").map { result ->
                when(result) {
                    is ApiResponse.Success -> {
                        @Suppress("UNCHECKED_CAST")
                        val routes:List<RoutesRecord> = result.data?.data as List<RoutesRecord>
                        if(routes.isNotEmpty()) {
                            routes.map {
                                r ->
                                totalAccounts += r.TotalAccounts
                                assignmentDownloadComplete += 1
                            }

                            apiStateProgress.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                    message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                    statusCode = ConstantData.SUCESS_CODE,
                                    isFinish = false,
                                    action = "fetchRoutes"
                                )
                            )

                            downloadRoutes(token, pageNo+1, readerID, deviceID)
                        }else{
                            apiStateProgress.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                    message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                    statusCode = ConstantData.SUCESS_CODE,
                                    isFinish = true,
                                    action = "fetchRoutes"
                                )
                            )
                        }
                    }

                    is ApiResponse.Error -> {
                        if(result.data?.responseCode == ConstantData.UNAUTHORIZE_CODE) {
                            apiStateProgress.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.ERROR,
                                    message = "",
                                    statusCode = ConstantData.UNAUTHORIZE_CODE,
                                    isFinish = true,
                                    action = "fetchRoutes"
                                )
                            )
                        }else{
                            apiStateProgress.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.ERROR,
                                    message = result.data?.message ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                                    statusCode = result.data?.responseCode ?: ConstantData.INTERNAL_ERROR_CODE,
                                    isFinish = true,
                                    action = "fetchRoutes"
                                )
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

    //region UPDATE DOWNLOAD STATUS
    fun updateDownloadStatus(routeId:Int,token:String) {
       viewModelScope.launch {
            repository.updateDownloadStatus(
                token = token,
                routeId = routeId,
                "updateDownloadStatus").map {
                    result ->
                when(result) {
                    is ApiResponse.Success -> {
                        viewModelScope.launch(Dispatchers.Main) {
                            apiStateProgress.value = ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                statusCode = result.data?.responseCode ?: ConstantData.SUCESS_CODE,
                                isFinish = true,
                                action = "updateDownloadStatus"
                            )
                        }
                    }

                    is ApiResponse.Error -> {
                        apiStateProgress.value = ResponseState(
                            statusState = EnumClass.RESPONSE_STATUS.ERROR,
                            message = result.data?.message ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                            statusCode = result.data?.responseCode ?: ConstantData.INTERNAL_ERROR_CODE,
                            isFinish = false,
                            action = "updateDownloadStatus"
                        )
                    }

                    else -> {

                    }
                }
            }.launchIn(this)
       }
    }
    //endregion

    //region UPDATE READ ASSIGNMENT
    fun updateReadAssignment(routeId:Int,token:String) {
        viewModelScope.launch {
            repository.updateAssignmentRead(
                token = token,
                routeId = routeId).map {
                    result ->
                when(result) {
                    is ApiResponse.Success -> {
                        viewModelScope.launch(Dispatchers.Main) {
                            apiStateAssignmentReadProgress.value = ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                statusCode = result.data?.responseCode ?: ConstantData.SUCESS_CODE,
                                isFinish = true,
                                action = "updateReadAssignment"
                            )
                        }
                    }

                    is ApiResponse.Error -> {
                        apiStateAssignmentReadProgress.value = ResponseState(
                            statusState = EnumClass.RESPONSE_STATUS.ERROR,
                            message = result.data?.message ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                            statusCode = result.data?.responseCode ?: ConstantData.INTERNAL_ERROR_CODE,
                            isFinish = false,
                            action = "updateReadAssignment"
                        )
                    }

                    else -> {

                    }
                }
            }.launchIn(this)
        }
    }
    //endregion

    //region UPDATE UPLOAD ASSIGNMENT
    fun updateUploadAssignment(routeId:Int,token:String) {
        viewModelScope.launch {
            repository.updateAssignmentUpload(
                token = token,
                routeId = routeId).map {
                    result ->
                when(result) {
                    is ApiResponse.Success -> {
                        viewModelScope.launch(Dispatchers.Main) {
                            apiStateAssignmentUploadStatusProgress.value = ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                statusCode = result.data?.responseCode ?: ConstantData.SUCESS_CODE,
                                isFinish = true,
                                action = "updateReadAssignment"
                            )
                        }
                    }

                    is ApiResponse.Error -> {
                        apiStateAssignmentUploadStatusProgress.value = ResponseState(
                            statusState = EnumClass.RESPONSE_STATUS.ERROR,
                            message = result.data?.message ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                            statusCode = result.data?.responseCode ?: ConstantData.INTERNAL_ERROR_CODE,
                            isFinish = false,
                            action = "updateReadAssignment"
                        )
                    }

                    else -> {

                    }
                }
            }.launchIn(this)
        }
    }
    //endregion
}