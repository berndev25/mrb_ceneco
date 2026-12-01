package com.gte.meterreadingceneco.main_feature.presentation.data_model

import com.gte.meterreadingceneco.main_feature.data.local.entity.TownEntity

data class Town(
    var ID: Int,
    var ProvinceCode: String,
    var AreaCode: String,
    var TownCode: String,
    var CityMunicipalityName: String,
    var ZipCode: String,
    var Extra1: String,
    var Extra2: String,
    var Extra3: String,
    var Extra4: String
) {
    fun toEntity(): TownEntity {
        return TownEntity(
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
