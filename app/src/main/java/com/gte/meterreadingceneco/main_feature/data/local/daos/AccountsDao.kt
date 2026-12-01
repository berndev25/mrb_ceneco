package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.gte.meterreadingceneco.main_feature.data.local.entity.AccountsEntity


@Dao
interface AccountsDao {
    @Insert
    suspend fun insertAccounts(accounts: AccountsEntity)
    @Update
    suspend fun updateAccount(data: AccountsEntity)
    @Query("SELECT * FROM accounts WHERE TRIM(LOWER(reading_status)) =:readStatus AND route_code =:routeId ORDER BY CAST(sequenceNo AS INTEGER)")
    fun getAccountList(readStatus:String,routeId:String): LiveData<List<AccountsEntity>>
    @Query("SELECT * FROM accounts WHERE (TRIM(LOWER(reading_status)) =:notFound OR TRIM(LOWER(reading_status)) =:verificationStatus) AND route_code =:routeId ORDER BY CAST(sequenceNo AS INTEGER)")
    fun getAccountListForVerification(notFound:String,verificationStatus:String,routeId:String): LiveData<List<AccountsEntity>>
    @Query("UPDATE accounts SET reading_status =:status, upload_status =:uploadStatus WHERE pID =:pID")
    suspend fun updateStatus(status: String,uploadStatus:Int,pID: Int)
    @Query("UPDATE accounts SET reading_status =:status, notes4 =:errorMessage WHERE pID =:pID")
    suspend fun updateUploadError(status: String,errorMessage:String,pID: Int)
    @Query("SELECT * FROM accounts WHERE upload_status = 1 AND route_code =:routeId ORDER BY CAST(sequenceNo AS INTEGER)")
    fun getUploadedAccountList(routeId:String): LiveData<List<AccountsEntity>>
    @Query("SELECT * FROM accounts WHERE upload_status = 1")
    fun getAllUploadedAccounts():List<AccountsEntity>
    @Query("SELECT * FROM accounts WHERE (reading_status IS NULL OR reading_status = 'UNREAD') AND route_code =:routeId ORDER BY CAST(sequenceNo AS INTEGER)")
    fun getUnreadAccountList(routeId:String): LiveData<List<AccountsEntity>>
    @Query("SELECT * FROM accounts WHERE (reading_status IS NULL OR reading_status = 'UNREAD') AND route_code =:routeId AND CAST(sequenceNo AS INTEGER) > :sequenceNo ORDER BY CAST(sequenceNo as INTEGER) limit 1")
    fun searchUnreadAccount(routeId:String,sequenceNo:Int): AccountsEntity?
    @Query("SELECT * FROM accounts WHERE account_id =:accNo")
    fun getAccount(accNo:String): AccountsEntity?
    @Query("SELECT * FROM accounts")
    fun getAccountList():List<AccountsEntity>
    @Query("SELECT * FROM accounts WHERE route_code =:routeCode")
    fun accountFilteredByRouteCode(routeCode:String): List<AccountsEntity>

    @Query("SELECT * FROM accounts WHERE route_code =:routeCode AND TRIM(LOWER(reading_status)) =:readStatus")
    fun searchAccounts(routeCode:String,readStatus:String):List<AccountsEntity>
    @Query("SELECT * FROM accounts WHERE route_code =:routeCode AND reading_status IS NULL AND (account_id LIKE :text OR consumer_name LIKE :text OR meter_serial_no LIKE :text)")
    fun searchUnreadAccount(routeCode:String,text:String):List<AccountsEntity>
    @Query("SELECT * FROM accounts WHERE account_id LIKE :text OR consumer_name LIKE :text OR meter_serial_no LIKE :text")
    fun searchAccountList(text:String):List<AccountsEntity>

    @Query("UPDATE accounts SET latitude =:lat, longitude =:lon WHERE account_id =:accountId")
    fun updateCoordinates(lat:String,lon:String,accountId:String)

    @Query("SELECT * FROM accounts WHERE reading_status <> 'UNREAD' AND reading_status <> 'ERROR' AND upload_status = 0")
    fun accountsToUpload():List<AccountsEntity>

    @Query("UPDATE accounts SET upload_status =:status WHERE account_id =:accountId")
    fun updateUploadStatus(accountId:String,status:Int)

    @Query("UPDATE accounts SET upload_status = 0")
    fun resetUpload()

    @Query("SELECT * FROM accounts")
    fun getLiveAccounts():LiveData<List<AccountsEntity>>
    @Query("DELETE FROM accounts")
    fun deleteAllAccounts()
    @Query("DELETE FROM sqlite_sequence WHERE name = 'accounts' ")
    fun clearKeysAccounts()

}