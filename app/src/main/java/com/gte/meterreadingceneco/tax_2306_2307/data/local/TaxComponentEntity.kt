package com.gte.meterreadingceneco.tax_2306_2307.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxComponentModel

@Entity(tableName = "tax_component")
data class TaxComponentEntity(
    @PrimaryKey(autoGenerate = true) var pID: Int,
    @ColumnInfo(name = "rate_component") var RateComponent: String,
    @ColumnInfo(name = "tax_code") var Taxcode: String,
){
    fun toTaxComponent():TaxComponentModel {
        return TaxComponentModel(
            pID, RateComponent, Taxcode
        )
    }
}

