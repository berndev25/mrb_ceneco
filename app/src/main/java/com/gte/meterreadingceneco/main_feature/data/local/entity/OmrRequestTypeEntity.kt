package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.presentation.data_model.OmrTypeModel

@Entity(tableName = "billing_request_type")
data class OmrRequestTypeEntity(
    @PrimaryKey(autoGenerate = true) var pID: Int,
    @ColumnInfo(name = "type_code") var TypeCode: String,
    @ColumnInfo(name = "type_desc") var TypeDesc: String
) {
    fun toOmrType(): OmrTypeModel {
        return OmrTypeModel(
            pID, TypeCode, TypeDesc
        )
    }
}
