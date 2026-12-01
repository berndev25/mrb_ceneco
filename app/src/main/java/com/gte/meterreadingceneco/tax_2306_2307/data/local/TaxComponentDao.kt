package com.gte.meterreadingceneco.tax_2306_2307.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface TaxComponentDao {
    @Insert
    suspend fun insertTaxComponent(taxComponentEntity: TaxComponentEntity)

    @Query("SELECT * FROM tax_component")
    suspend fun getTaxComponent(): List<TaxComponentEntity>

    @Query("DELETE FROM tax_component")
    suspend fun deleteTaxComponent()

    @Query("DELETE FROM sqlite_sequence WHERE name = 'tax_component' ")
    suspend fun clearKeys()
}