package com.gte.meterreadingceneco.main_feature.domain.util

import android.os.Build
import androidx.annotation.RequiresApi
import com.gte.meterreadingceneco.crypto.CryptoManager
import com.gte.meterreadingceneco.main_feature.data.local.entity.AccountsEntity
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesSchedulesEntity
import com.gte.meterreadingceneco.main_feature.data.local.entity.UserEntity
import javax.inject.Inject

class CrypDataImpl @Inject constructor() {

    @Inject
    lateinit var cryptoManager: CryptoManager

    @RequiresApi(Build.VERSION_CODES.M)
    fun <T> encrypt(data: T) {
        if(data is AccountsEntity) {
            val account = data as AccountsEntity
            account.AccountID = account.AccountID?.let { cryptoManager.encrypt(it.toByteArray()) }
            account.ConsumerName = account.ConsumerName?.let { cryptoManager.encrypt(it.toByteArray()) }
            account.BillingAddress = account.BillingAddress?.let { cryptoManager.encrypt(it.toByteArray()) }
            account.ConnectionAddress = account.ConnectionAddress?.let { cryptoManager.encrypt(it.toByteArray()) }
            account.MeterBrand = account.MeterBrand?.let { cryptoManager.encrypt(it.toByteArray()) }
            account.MeterSerialNo = account.MeterSerialNo?.let { cryptoManager.encrypt(it.toByteArray()) }
            account.PresentReading = account.PresentReading?.let { cryptoManager.encrypt(it.toByteArray()) }
            account.Consumption = account.Consumption?.let { cryptoManager.encrypt(it.toByteArray()) }
            if(account.DateRead?.isNotEmpty() == true) {
                account.DateRead = account.DateRead?.let { cryptoManager.encrypt(it.toByteArray()) }
            }
        } else if(data is UserEntity) {
            val user = data as UserEntity
            user.Token = cryptoManager.encrypt(user.Token.toByteArray())
            user.UserId = cryptoManager.encrypt(user.UserId.toByteArray())
        }else if(data is RatesSchedulesEntity) {
            val rateSched = data as RatesSchedulesEntity
            rateSched.Amount = cryptoManager.encrypt(rateSched.Amount.toByteArray())
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    fun <T> decrypt(data: T) {
        if(data is AccountsEntity) {
            val account = data as AccountsEntity
            account.AccountID = account.AccountID?.let { cryptoManager.decrypt(it) }
            account.ConsumerName = account.ConsumerName?.let { cryptoManager.decrypt(it) }
            account.BillingAddress = account.BillingAddress?.let { cryptoManager.decrypt(it) }
            account.ConnectionAddress = account.ConnectionAddress?.let { cryptoManager.decrypt(it) }
            account.MeterBrand = account.MeterBrand?.let { cryptoManager.decrypt(it) }
            account.MeterSerialNo = account.MeterSerialNo?.let { cryptoManager.decrypt(it) }
            account.PresentReading = account.PresentReading?.let { cryptoManager.decrypt(it) }
            account.Consumption = account.Consumption?.let { cryptoManager.decrypt(it) }

            if(account.DateRead?.isNotEmpty() == true) {
                account.DateRead = account.DateRead?.let { cryptoManager.decrypt(it) }
            }
        } else if(data is UserEntity) {
            val user = data as UserEntity
            user.Token = cryptoManager.decrypt(user.Token)
            user.UserId = cryptoManager.decrypt(user.UserId)
        }else if(data is RatesSchedulesEntity) {
            val rateSched = data as RatesSchedulesEntity
            rateSched.Amount = cryptoManager.decrypt(rateSched.Amount)
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    fun encryptString(text:String): String {
        return cryptoManager.encrypt(text.toByteArray())
    }
    @RequiresApi(Build.VERSION_CODES.M)
    fun decryptString(text:String): String {
        return cryptoManager.decrypt(text)
    }
}