package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.presentation.data_model.UserModel


@Entity(tableName = "user")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) var pID: Int,
    @ColumnInfo(name = "token") var Token: String,
    @ColumnInfo(name = "user_id") var UserId: String
) {
    fun toUser(): UserModel {
        return UserModel(
            pID, Token, UserId
        )
    }
}
