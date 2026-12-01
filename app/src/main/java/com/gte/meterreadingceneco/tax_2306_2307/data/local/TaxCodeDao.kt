package com.gte.meterreadingceneco.tax_2306_2307.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface TaxCodeDao {
    @Insert
    suspend fun insertTaxCode(taxCode: TaxCodeEntity)

    @Query("SELECT * FROM tax_code WHERE is_active =:isActive AND is_include_in_soa =:isIncludeSoa")
    suspend fun getTaxCode(isActive:Boolean,isIncludeSoa:Boolean): List<TaxCodeEntity>

    @Query("DELETE FROM tax_code")
    suspend fun deleteTaxCode()

    @Query("DELETE FROM sqlite_sequence WHERE name = 'tax_code' ")
    suspend fun clearKeys()
}