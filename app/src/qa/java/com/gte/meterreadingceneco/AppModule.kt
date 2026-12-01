package com.gte.meterreadingceneco

import android.app.Application
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.gte.meterreadingceneco.core.util.MyPreferences
import com.gte.meterreadingceneco.core.util.NativePref
import com.gte.meterreadingceneco.main_feature.data.AccountApi
import com.gte.meterreadingceneco.main_feature.data.AdminApi
import com.gte.meterreadingceneco.main_feature.data.BillingApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMyPreferences(app: Application) : MyPreferences {
        return MyPreferences.getInstance(app)
    }

    @Provides
    @Singleton
    fun provideBillingApi(): BillingApi {
        return Retrofit.Builder()
            .baseUrl(NativePref().getNative2())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BillingApi::class.java)
    }
    @Provides
    @Singleton
    fun provideAdminApi(): AdminApi {
        return Retrofit.Builder()
            .baseUrl(NativePref().getNative2())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AdminApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAccountApi(): AccountApi {
        return Retrofit.Builder()
            .baseUrl(NativePref().getNative2())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AccountApi::class.java)
    }

    @Provides
    @Singleton
    fun provideFusedLocationClient(app: Application) : FusedLocationProviderClient {
        return LocationServices.getFusedLocationProviderClient(app)
    }
}