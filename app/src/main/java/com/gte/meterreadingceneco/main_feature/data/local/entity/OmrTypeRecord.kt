package com.gte.meterreadingceneco.main_feature.data.local.entity

data class OmrTypeRecord(
    val CreatedBy: String,
    val CreatedDate: String,
    val Extra1: String,
    val Extra2: String,
    val Extra3: String,
    val Extra4: String,
    val ID: Int,
    val Notes1: String,
    val Notes2: String,
    val Notes3: String,
    val Notes4: String,
    val OrderSeq: Int,
    val TypeCode: String,
    val TypeDesc: String,
    val TypeGroup: String,
    val UpdatedBy: String,
    val UpdatedDate: String
){
    fun toOmrEntity():OmrRequestTypeEntity {
        return OmrRequestTypeEntity(
            pID = 0,
            TypeCode = TypeCode,
            TypeDesc = TypeDesc
        )
    }
}