package com.gte.meterreadingceneco.di

import com.gte.meterreadingceneco.analytics.data.repository.AnalyticsRepositoryImpl
import com.gte.meterreadingceneco.analytics.domain.repository.IAnalyticsRepository
import com.gte.meterreadingceneco.analytics.domain.util.AnalyticUtil
import com.gte.meterreadingceneco.analytics.domain.util.IAnalyticUtil
import com.gte.meterreadingceneco.change_password.data.repository.UpdatePasswordImpl
import com.gte.meterreadingceneco.change_password.domain.repository.IUpdatePassword
import com.gte.meterreadingceneco.main_feature.data.repositories.AccountsRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.ArrearsRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.AveragingRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.DataToUploadImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.ExportComputationRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.FoundRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.LifeLinePolicyRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.LocalThresholdRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.OMRTypeRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.PolicyRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.RateChargesRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.RateScheduleRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.RateSegmentRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.RemarksRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.RemoteThresholdRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.RoutesRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.TownRepositoryImpl
import com.gte.meterreadingceneco.main_feature.data.repositories.UserRepositoryImpl
import com.gte.meterreadingceneco.main_feature.domain.repositories.IAccountsRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IArrearsRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IAveragingRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IDataToUpload
import com.gte.meterreadingceneco.main_feature.domain.repositories.IExportComputationRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IFoundRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.ILifeLinePolicyRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.ILocalThresholdRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IOMRTypeRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRateChargesRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRateScheduleRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRateSegmentRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRemarksRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRemoteThresholdRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRoutesRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.ISeniorPolicyRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.ITownRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IUserRepository
import com.gte.meterreadingceneco.tax_2306_2307.data.repository.LocalTaxCodeRepositoryImpl
import com.gte.meterreadingceneco.tax_2306_2307.data.repository.LocalTaxComponentRepositoryImpl
import com.gte.meterreadingceneco.tax_2306_2307.data.repository.RemoteTaxCodeRepositoryImpl
import com.gte.meterreadingceneco.tax_2306_2307.data.repository.RemoteTaxComponentRepositoryImpl
import com.gte.meterreadingceneco.tax_2306_2307.domain.repository.ILocalTaxCodeRepository
import com.gte.meterreadingceneco.tax_2306_2307.domain.repository.ILocalTaxComponentRepository
import com.gte.meterreadingceneco.tax_2306_2307.domain.repository.IRemoteTaxCodeRepository
import com.gte.meterreadingceneco.tax_2306_2307.domain.repository.IRemoteTaxComponentRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindUserRepository(accountRepositoryImpl: UserRepositoryImpl): IUserRepository

    @Binds
    @Singleton
    abstract fun bindRoutesRepository(routesRepositoryImpl: RoutesRepositoryImpl): IRoutesRepository

    @Binds
    @Singleton
    abstract fun bindFieldRemarksRepository(remarksRepositoryImpl: RemarksRepositoryImpl): IRemarksRepository
    @Binds
    @Singleton
    abstract fun bindRateScheduleRepository(rateScheduleRepositoryImpl: RateScheduleRepositoryImpl): IRateScheduleRepository
    @Binds
    @Singleton
    abstract fun bindAccountsRepository(accountRepositoryImpl: AccountsRepositoryImpl): IAccountsRepository
    @Binds
    @Singleton
    abstract fun bindSeniorPolicyRepository(seniorPolicyImpl: PolicyRepositoryImpl): ISeniorPolicyRepository
    @Binds
    @Singleton
    abstract fun bindLifeLinePolicyRepository(lifeLinePolicyRepositoryImpl: LifeLinePolicyRepositoryImpl): ILifeLinePolicyRepository
    @Binds
    @Singleton
    abstract fun bindTownRepository(townRepositoryImpl: TownRepositoryImpl): ITownRepository
    @Binds
    @Singleton
    abstract fun bindORMTypeRepository(omrTypeRepositoryImpl: OMRTypeRepositoryImpl): IOMRTypeRepository
    @Binds
    @Singleton
    abstract fun bindAveragingRepository(averagingRepositoryImpl: AveragingRepositoryImpl): IAveragingRepository
    @Binds
    @Singleton
    abstract fun bindArrearsRepository(arrearsRepositoryImpl: ArrearsRepositoryImpl): IArrearsRepository
    @Binds
    @Singleton
    abstract fun bindRateSegmentRepository(rateSegmentRepositoryImpl: RateSegmentRepositoryImpl): IRateSegmentRepository
    @Binds
    @Singleton
    abstract fun bindRateChargeRepository(rateChargesRepositoryImpl: RateChargesRepositoryImpl): IRateChargesRepository
    @Binds
    @Singleton
    abstract fun bindExportComputationRepository(exportComputationRepositoryImpl: ExportComputationRepositoryImpl): IExportComputationRepository
    @Binds
    @Singleton
    abstract fun bindFoundRepository(foundRepository: FoundRepositoryImpl): IFoundRepository
    @Binds
    @Singleton
    abstract fun bindAnalyticsRepository(analyticsRepository: AnalyticsRepositoryImpl): IAnalyticsRepository
    @Binds
    @Singleton
    abstract fun bindAnalyticsUtil(analyticUtil: AnalyticUtil): IAnalyticUtil
    @Binds
    @Singleton
    abstract fun bindThresholdRemoteRepository(repositoryImpl: RemoteThresholdRepositoryImpl): IRemoteThresholdRepository
    @Binds
    @Singleton
    abstract fun bindThresholdLocalRepository(repositoryImpl: LocalThresholdRepositoryImpl): ILocalThresholdRepository
    @Binds
    @Singleton
    abstract fun bindRemoteTaxCodeRepository(repositoryImpl: RemoteTaxCodeRepositoryImpl): IRemoteTaxCodeRepository
    @Binds
    @Singleton
    abstract fun bindRemoteTaxComponentRepository(repositoryImpl: RemoteTaxComponentRepositoryImpl): IRemoteTaxComponentRepository
    @Binds
    @Singleton
    abstract fun bindLocalTaxComponentRepository(repositoryImpl: LocalTaxComponentRepositoryImpl): ILocalTaxComponentRepository
    @Binds
    @Singleton
    abstract fun bindLocalTaxCodeRepository(repositoryImpl: LocalTaxCodeRepositoryImpl): ILocalTaxCodeRepository
    @Binds
    @Singleton
    abstract fun bindUpdatePasswordRepository(repositoryImpl: UpdatePasswordImpl): IUpdatePassword
    @Binds
    @Singleton
    abstract fun bindDataToUploadRepository(repositoryImpl: DataToUploadImpl): IDataToUpload

}