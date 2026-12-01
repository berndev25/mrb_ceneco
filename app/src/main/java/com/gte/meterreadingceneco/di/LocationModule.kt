package com.gte.meterreadingceneco.di

import com.gte.meterreadingceneco.location.domain.ILocationRepository
import com.gte.meterreadingceneco.location.data.LocationRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LocationModule {

    @Binds
    @Singleton
    abstract fun bindLocation(locationRepositoryImpl: LocationRepositoryImpl) : ILocationRepository
}