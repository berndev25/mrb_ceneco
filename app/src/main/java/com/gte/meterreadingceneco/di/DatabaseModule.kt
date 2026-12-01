package com.gte.meterreadingceneco.di

import android.content.Context
import androidx.room.Room
import com.gte.meterreadingceneco.analytics.data.local.AnalyticsDao
import com.gte.meterreadingceneco.tax_2306_2307.data.local.TaxCodeDao
import com.gte.meterreadingceneco.tax_2306_2307.data.local.TaxComponentDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext appContext: Context): com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB {
        return Room.databaseBuilder(
            appContext,
            com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB::class.java,
            "mrbceneco.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideRoutesDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.RouteAssignmentDao {
        return database.routeAssignmentDao()
    }

    @Provides
    fun provideAccountsDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.AccountsDao {
        return database.accountsDao()
    }

    @Provides
    fun provideUserDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.UserDao {
        return database.userDao()
    }

    @Provides
    fun provideFieldRemarksDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.FieldRemarksDao {
        return database.fieldRemarksDao()
    }
    @Provides
    fun provideRateScheduleDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.RateScheduleDao {
        return database.rateScheduleDao()
    }

    @Provides
    fun provideSeniorPolicyDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.SeniorPolicyDao {
        return database.seniorPolicyDao()
    }

    @Provides
    fun provideLifeLinePolicyDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.LifeLinePolicyDao {
        return database.lifeLinePolicyDao()
    }
    @Provides
    fun provideTownDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.TownDao {
        return database.townsDao()
    }
    @Provides
    fun provideOMRTypeDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.OMRTypeDao {
        return database.omrTypeDao()
    }
    @Provides
    fun provideAveragingDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.AveragingDao {
        return database.averagingDao()
    }
    @Provides
    fun provideArrearsDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.ArrearsDao {
        return database.arrearsDao()
    }
    @Provides
    fun provideRateSegmentDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.RateSegmentDao {
        return database.rateSegmentDao()
    }
    @Provides
    fun provideRateChargeDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.RateChargesDao {
        return database.rateChargeDao()
    }
    @Provides
    fun provideExportComputationDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.ExportComputationDao {
        return database.exportComputationDao()
    }
    @Provides
    fun provideFoundDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.FoundMetersDao {
        return database.foundMetersDao()
    }
    @Provides
    fun provideAnalyticsDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): AnalyticsDao {
        return database.analyticsDao()
    }
    @Provides
    fun provideThresholdDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): com.gte.meterreadingceneco.main_feature.data.local.daos.ThresholdDao {
        return database.thresholdDao()
    }
    @Provides
    fun provideTaxCodeDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): TaxCodeDao {
        return database.taxCodeDao()
    }
    @Provides
    fun provideTaxComponentDao(database: com.gte.meterreadingceneco.main_feature.data.local.MRBCenecoDB): TaxComponentDao {
        return database.taxComponentDao()
    }
}