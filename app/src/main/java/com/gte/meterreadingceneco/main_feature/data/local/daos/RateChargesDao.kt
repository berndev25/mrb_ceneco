package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesChargeEntity


@Dao
interface RateChargesDao {
    @Insert
    suspend fun insertCharges(data: RatesChargeEntity)

    @Update
    suspend fun updateCharges(data: RatesChargeEntity)

    @Query("DELETE FROM rates_charges")
    suspend fun deleteRateCharges()
    @Query("DELETE FROM sqlite_sequence WHERE name = 'rates_charges' ")
    suspend fun clearKeysRatesCharges()

    @Query("SELECT * FROM rates_charges WHERE account_id =:accountId ORDER BY rate_segment_code,print_order")
    suspend fun getCharges(accountId:String):List<RatesChargeEntity>

    @Query("DELETE FROM rates_charges WHERE account_id =:accountID")
    suspend fun deleteRateCharges(accountID:String)
}