package com.gte.meterreadingceneco.main_feature.data.local.entity

data class CenecoUser(
    val IsSuperAdmin: Boolean,
    val Portals: List<String>,
    val Profile: String,
    val Roles: List<String>,
    val UserId: String
)