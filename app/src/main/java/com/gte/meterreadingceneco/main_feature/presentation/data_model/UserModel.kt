package com.gte.meterreadingceneco.main_feature.presentation.data_model

import com.gte.meterreadingceneco.main_feature.data.local.entity.UserEntity

data class UserModel(
    var pID: Int,
    var Token: String,
    var UserId:String
) {
    fun toUserEntity(): UserEntity {
        return UserEntity(
            pID, Token, UserId
        )
    }
}
