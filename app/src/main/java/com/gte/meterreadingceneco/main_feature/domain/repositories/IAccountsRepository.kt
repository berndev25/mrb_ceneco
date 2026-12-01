package com.gte.meterreadingceneco.main_feature.domain.repositories

import androidx.lifecycle.LiveData
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.data.local.entity.AccountsEntity
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadNotFound
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadReadingModel
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import kotlinx.coroutines.flow.Flow


interface IAccountsRepository {
    suspend fun fetchAccounts(token:String,reference:String,routeId:Int,pageNo:Int,page_size:Int,requestTag:String) : Flow<ApiResponse<Results>>
    suspend fun uploadReading(token:String, data: UploadReadingModel, readingStatus: EnumClass.AccountEnumStatus) : Flow<ApiResponse<Results>>
    suspend fun uploadNotFoundReading(token:String, data: UploadNotFound) : Flow<ApiResponse<Results>>
    suspend fun insertAccounts(accounts: AccountsEntity)
    suspend fun updateAccount(data: AccountsEntity)
    suspend fun updateStatus(status: String,uploadStatus:Int,pID: Int)
    fun getAccountList(readStatus:String,routeId:String): LiveData<List<AccountsEntity>>
    fun getAccountListOfVerificationAndNotFound(notFound:String,verificationStatus:String,routeId:String): LiveData<List<AccountsEntity>>
    fun getUploadedAccountList(routeId:String): LiveData<List<AccountsEntity>>
    fun getUnreadAccountList(routeId:String): LiveData<List<AccountsEntity>>
    suspend fun searchUnreadAccount(routeId:String,sequenceNo:Int): Account?
    suspend fun getAccountList():List<AccountsEntity>
    suspend fun searchUsingSerialAndAccountId(text:String): Account?
    suspend fun searchUsingSerialAndAccountId(routeCode:String,text:String): Account?
    suspend fun searchAccount(routeCode:String,text:String,readStatus:String):List<Account>
    suspend fun searchAccountList(text:String):List<Account>
    suspend fun deleteAllAccounts()
    suspend fun clearKeysAccounts()
    suspend fun accountsToUpload():List<AccountsEntity>
    suspend fun updateUploadStatus(accountId:String,status:Int)
    fun getLiveAccounts(): LiveData<List<AccountsEntity>>
    fun getAllUploadedAccounts():List<Account>

}