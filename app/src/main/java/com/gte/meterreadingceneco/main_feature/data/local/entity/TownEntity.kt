package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Town

@Entity(tableName = "towns")
data class TownEntity(
    @PrimaryKey(autoGenerate = true) var ID: Int,
    @ColumnInfo(name = "province_code") var ProvinceCode: String,
    @ColumnInfo(name = "area_code") var AreaCode: String,
    @ColumnInfo(name = "town_code") var TownCode: String,
    @ColumnInfo(name = "municipality") var CityMunicipalityName: String,
    @ColumnInfo(name = "zipcode") var ZipCode: String,
    @ColumnInfo(name = "extra1") var Extra1: String,
    @ColumnInfo(name = "extra2") var Extra2: String,
    @ColumnInfo(name = "extra3") var Extra3: String,
    @ColumnInfo(name = "extra4") var Extra4: String
) {
    fun toTownModel(): Town {
        return Town(
            ID,
            ProvinceCode,
            AreaCode,
            TownCode,
            CityMunicipalityName,
            ZipCode,
            Extra1,
            Extra2,
            Extra3,
            Extra4
        )
    }
}
