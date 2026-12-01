package com.gte.meterreadingceneco.location.domain.usecase

import android.content.Context
import android.location.LocationManager
import com.gte.meterreadingceneco.location.domain.ILocationRepository
import javax.inject.Inject

class LocationUseCase @Inject constructor(
    private val locationRepository: ILocationRepository
) {

    suspend fun getCurrentLocation() = locationRepository.getCurrentLocation()

    fun isLocationEnabled(context: Context):Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(
            LocationManager.NETWORK_PROVIDER)
    }
}