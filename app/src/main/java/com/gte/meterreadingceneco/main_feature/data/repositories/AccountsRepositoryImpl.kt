package com.gte.meterreadingceneco.main_feature.data.repositories

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.LiveData
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import com.gte.meterreadingceneco.main_feature.data.local.daos.AccountsDao
import com.gte.meterreadingceneco.main_feature.data.local.entity.AccountsEntity
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadNotFound
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadReadingModel
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.domain.repositories.IAccountsRepository
import com.gte.meterreadingceneco.main_feature.domain.util.CrypDataImpl
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

class AccountsRepositoryImpl @Inject constructor(
    private val accountsDao: AccountsDao,
    private val api: BillingApi,
    private val crypData: CrypDataImpl
) : IAccountsRepository {
    override suspend fun insertAccounts(accounts: AccountsEntity) {
        accountsDao.insertAccounts(accounts)
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun updateAccount(data: AccountsEntity) {
        crypData.encrypt(data)
        accountsDao.updateAccount(data)
    }

    override suspend fun updateStatus(status: String, uploadStatus: Int, pID: Int) {
        accountsDao.updateStatus(status, uploadStatus, pID)
    }

    override fun getAccountList(
        readStatus: String,
        routeId: String
    ): LiveData<List<AccountsEntity>> {
        return accountsDao.getAccountList(readStatus, routeId)
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun getAllUploadedAccounts(): List<Account> {
        return accountsDao.getAllUploadedAccounts().map {
            val a = it
            crypData.decrypt(a)
            a.toAccount()
        }
    }

    override suspend fun getAccountList(): List<AccountsEntity> {
        return accountsDao.getAccountList()
    }

    override fun getAccountListOfVerificationAndNotFound(
        notFound: String,
        verificationStatus: String,
        routeId: String
    ): LiveData<List<AccountsEntity>> {
        return accountsDao.getAccountListForVerification(notFound, verificationStatus, routeId)
    }

    override fun getUploadedAccountList(routeId: String): LiveData<List<AccountsEntity>> {
        return accountsDao.getUploadedAccountList(routeId)
    }

    override fun getUnreadAccountList(routeId: String): LiveData<List<AccountsEntity>> {
        return accountsDao.getUnreadAccountList(routeId)
    }

    //CALLED THIS FUNCTION FOR NEXT ACCOUNT DISPLAYED
    //AFTER READING
    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun searchUnreadAccount(routeId: String, sequenceNo: Int): Account? {
        val accounts = accountsDao.searchUnreadAccount(routeId, sequenceNo)
        accounts?.let {
            val acc = it
            crypData.decrypt(acc)
            return acc.toAccount()
        }

        return null
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun searchUsingSerialAndAccountId(text: String): Account? {
        return accountsDao.getAccountList().map {
            val acc = it
            crypData.decrypt(acc)
            acc.toAccount()
        }.firstOrNull {
            it.AccountID == text || it.MeterSerialNo!! == text
        }
    }

    //THIS IS CALLED FROM HOME FRAGMENT
    //SCANNING METER SERIAL BAR CODE
    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun searchUsingSerialAndAccountId(routeCode: String, text: String): Account? {
        return accountsDao.accountFilteredByRouteCode(routeCode = routeCode).map {
            val acc = it
            crypData.decrypt(acc)
            acc.toAccount()
        }.firstOrNull {
            it.AccountID == text || it.MeterSerialNo!! == text
        }
    }

    //THIS IS CALLED FROM ACCOUNT LIST ACTIVITY
    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun searchAccount(
        routeCode: String,
        text: String,
        readStatus: String
    ): List<Account> {
        return accountsDao.searchAccounts(routeCode, readStatus.lowercase()).map {
            val acc = it
            crypData.decrypt(acc)
            acc.toAccount()
        }.filter {
            it.AccountID!!.contains(text) || it.ConsumerName!!.contains(text) || it.MeterSerialNo!!.contains(
                text
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun searchAccountList(text: String): List<Account> {
        val dTxt = crypData.encryptString(text)
        return accountsDao.searchAccountList(dTxt).map {
            val acc = it
            crypData.decrypt(acc)
            acc.toAccount()
        }
    }

    override suspend fun deleteAllAccounts() {
        accountsDao.deleteAllAccounts()
    }

    override suspend fun clearKeysAccounts() {
        accountsDao.clearKeysAccounts()
    }

    override suspend fun accountsToUpload(): List<AccountsEntity> {
        return accountsDao.accountsToUpload()
    }

    override suspend fun updateUploadStatus(accountId: String, status: Int) {
        accountsDao.updateUploadStatus(accountId, status)
    }

    override fun getLiveAccounts(): LiveData<List<AccountsEntity>> {
        return accountsDao.getLiveAccounts()
    }

    //region FETCH ACCOUNT
    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun fetchAccounts(
        token: String,
        reference: String,
        routeId: Int,
        pageNo: Int,
        page_size: Int,
        requestTag: String
    ): Flow<ApiResponse<Results>> = flow {

        emit(ApiResponse.Loading())

        try {
            val response = api.fetchAccounts(
                forDownloadReference = reference,
                pageNo = pageNo,
                page_size = page_size,
                token = "Bearer $token"
            )

            if (response.result_code == ConstantData.API_SUCCESS_CODE) {
                response.records.map { accounts ->
                    val ac = accounts.toAccountsEntity()
                    crypData.encrypt(ac)
                    ac.RouteRef = routeId
                    accountsDao.insertAccounts(ac)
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
                )
            )
        }
    }
    //endregion

    //region UPLOAD READING
    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun uploadReading(
        token: String,
        data: UploadReadingModel,
        readingStatus: EnumClass.AccountEnumStatus
    ): Flow<ApiResponse<Results>> = flow {

        try {
            val response = if (readingStatus == EnumClass.AccountEnumStatus.FORVERIFICATION) {
                api.uploadReadingForVerification(
                    token = "Bearer $token",
                    readingData = data
                )
            } else {
                api.uploadReading(
                    token = "Bearer $token",
                    readingData = data
                )
            }

            if (response.result_code == ConstantData.API_SUCCESS_CODE) {
                accountsDao.updateStatus(
                    EnumClass.AccountEnumStatus.UPLOADED.toString(),
                    1,
                    pID = data.ID
                )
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
                if (response.result_msg == "Record already exist.") {
                    accountsDao.updateStatus(
                        EnumClass.AccountEnumStatus.UPLOADED.toString(),
                        1,
                        pID = data.ID
                    )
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
                } else if (response.result_msg.contains("Missing/Invalid token")) {
                    //no updating actions
                    emit(
                        ApiResponse.Error(
                            data = Results(
                                message = response.result_msg,
                                responseCode = ConstantData.UNAUTHORIZE_CODE,
                                dataCount = 0,
                                data = null
                            )
                        )
                    )
                }
                //Invalid value for Current Reading.
                //Bill month must be greater than or equal to the previous bill month.
                //Invalid value for Current Reading.
                //Invalid computed value for Consumption.
                else {
                    accountsDao.updateUploadError(
                        EnumClass.AccountEnumStatus.ERROR.toString(),
                        response.result_msg,
                        pID = data.ID
                    )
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
            //Log.e("Upload","response - $e")
            val httpCode = if (e.code() == 401) {
                ConstantData.UNAUTHORIZE_CODE
            } else {
                ConstantData.API_EXCEPTION_ERROR_CODE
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
            //Log.e("Upload","IOException - $e")
            emit(
                ApiResponse.Error(
                    data = Results(
                        message = e.message.toString(),
                        responseCode = ConstantData.API_EXCEPTION_ERROR_CODE,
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
                        responseCode = ConstantData.API_EXCEPTION_ERROR_CODE,
                        dataCount = 0,
                        data = null
                    )
                )
            )
        }
    }
//endregion

    //region UPLOAD NOT FOUND
    @RequiresApi(Build.VERSION_CODES.M)
    override suspend fun uploadNotFoundReading(
        token: String,
        data: UploadNotFound
    ): Flow<ApiResponse<Results>> = flow {
        try {
            val response = api.uploadNotFoundReading(
                token = "Bearer $token",
                readingData = data
            )

            if (response.result_code == ConstantData.API_SUCCESS_CODE) {
                accountsDao.updateStatus(
                    EnumClass.AccountEnumStatus.UPLOADED.toString(),
                    1,
                    pID = data.ID
                )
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
                    accountsDao.updateStatus(
                        EnumClass.AccountEnumStatus.UPLOADED.toString(),
                        1,
                        pID = data.ID
                    )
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
                    accountsDao.updateUploadError(
                        EnumClass.AccountEnumStatus.ERROR.toString(),
                        response.result_msg,
                        pID = data.ID
                    )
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
                )
            )
        }
    }
    //endregion
}