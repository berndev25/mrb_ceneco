package com.gte.meterreadingceneco.main_feature.data.local.entity

data class TownRecord(
    val AreaCode: String,
    val CityMunicipalityName: String,
    val CreatedBy: String,
    val CreatedDate: String,
    val Extra1: String,
    val Extra2: String,
    val Extra3: String,
    val Extra4: String,
    val Id: Int,
    val Notes1: String,
    val Notes2: String,
    val Notes3: String,
    val Notes4: String,
    val ProvinceCode: String,
    val TownCode: String,
    val UpdatedBy: String,
    val UpdatedDate: String,
    val ZipCode: String
) {
    fun toTownEntity(): TownEntity {
        return TownEntity(
            ID = 0,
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