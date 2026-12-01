package com.gte.meterreadingceneco.location.domain

import android.location.Location

interface ILocationRepository {
    suspend fun getCurrentLocation(): Location?
}