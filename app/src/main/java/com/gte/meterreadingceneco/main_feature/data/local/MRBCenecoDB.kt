package com.gte.meterreadingceneco.main_feature.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.gte.meterreadingceneco.analytics.data.local.AnalyticsDao
import com.gte.meterreadingceneco.main_feature.data.local.entity.*
import com.gte.meterreadingceneco.tax_2306_2307.data.local.TaxCodeDao
import com.gte.meterreadingceneco.tax_2306_2307.data.local.TaxCodeEntity
import com.gte.meterreadingceneco.tax_2306_2307.data.local.TaxComponentDao
import com.gte.meterreadingceneco.tax_2306_2307.data.local.TaxComponentEntity


@Database(
    entities = [RoutesAssignmentEntity::class, AccountsEntity::class,
        FoundMetersEntity::class, UserEntity::class,
        PolicyEntity::class, RatesSchedulesEntity::class, AverageConsumptionEntity::class,
        RatesChargeEntity::class, LifeLinePolicyEntity::class, ArrearsEntity::class,
        ExportRateComputation::class, TownEntity::class, ReaderDeviceEntity::class,
        OmrRequestTypeEntity::class, RateSegmentEntity::class, RemarksEntity::class,
               ThresholdEntity::class,TaxCodeEntity::class,TaxComponentEntity::class],
    version = 1, exportSchema = false
)
abstract class MRBCenecoDB : RoomDatabase() {
    // MARK -- it is READER MODEL
    abstract fun routeAssignmentDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.RouteAssignmentDao
    abstract fun accountsDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.AccountsDao
    abstract fun foundMetersDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.FoundMetersDao
    abstract fun rateScheduleDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.RateScheduleDao
    abstract fun userDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.UserDao
    abstract fun fieldRemarksDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.FieldRemarksDao
    abstract fun seniorPolicyDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.SeniorPolicyDao
    abstract fun lifeLinePolicyDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.LifeLinePolicyDao
    abstract fun townsDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.TownDao
    abstract fun omrTypeDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.OMRTypeDao
    abstract fun averagingDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.AveragingDao
    abstract fun arrearsDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.ArrearsDao
    abstract fun rateSegmentDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.RateSegmentDao
    abstract fun rateChargeDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.RateChargesDao
    abstract fun exportComputationDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.ExportComputationDao
    abstract fun analyticsDao(): AnalyticsDao
    abstract fun thresholdDao(): com.gte.meterreadingceneco.main_feature.data.local.daos.ThresholdDao
    abstract fun taxCodeDao(): TaxCodeDao
    abstract fun taxComponentDao(): TaxComponentDao
}