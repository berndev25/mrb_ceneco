package com.gte.meterreadingceneco.main_feature.data.remote.dto

import com.gte.meterreadingceneco.main_feature.data.local.entity.CenecoUser
import com.gte.meterreadingceneco.main_feature.data.local.entity.UserEntity


data class UserDto(
    val CenecoUser: CenecoUser,
    val Code: String,
    val Description: String,
    val Expiration: String,
    val Token: String
){
    fun toUserEntity(): UserEntity {
        return UserEntity(
            pID = 0,
            Token = Token,
            UserId = CenecoUser.UserId
        )
    }
}