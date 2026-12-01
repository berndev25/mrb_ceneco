package com.gte.meterreadingceneco.tax_2306_2307.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxCodeModel

@Entity(tableName = "tax_code")
data class TaxCodeEntity(
    @PrimaryKey(autoGenerate = true) var pID: Int,
    @ColumnInfo(name = "is_active") var IsActive: Boolean,
    @ColumnInfo(name = "is_include_in_soa") var IsIncludeinSOA: Boolean,
    @ColumnInfo(name = "multiplier") var Multiplier: Double,
    @ColumnInfo(name = "tax_code") var Taxcode: String,
    @ColumnInfo(name = "details") var Details: String
) {
    fun toTaxCodeModel(): TaxCodeModel {
        return TaxCodeModel(
            pID, IsActive, IsIncludeinSOA, Multiplier, Taxcode, Details
        )
    }
}
