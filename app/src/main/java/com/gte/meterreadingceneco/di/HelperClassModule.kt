package com.gte.meterreadingceneco.di

import com.gte.meterreadingceneco.generate_bill_and_printing.data.repository.LowerVoltageImpl
import com.gte.meterreadingceneco.generate_bill_and_printing.data.repository.NetMeteringImpl
import com.gte.meterreadingceneco.generate_bill_and_printing.data.repository.ResidentialImpl
import com.gte.meterreadingceneco.generate_bill_and_printing.domain.repository.ILowerVoltage
import com.gte.meterreadingceneco.generate_bill_and_printing.domain.repository.INetMeteringReading
import com.gte.meterreadingceneco.generate_bill_and_printing.domain.repository.IResidentialReading
import com.gte.meterreadingceneco.main_feature.data.repositories.KwhUseImpl
import com.gte.meterreadingceneco.generate_bill_and_printing.data.repository.charge_computations.RateComponentChargeImpl
import com.gte.meterreadingceneco.main_feature.domain.repositories.IKwhUse
import com.gte.meterreadingceneco.generate_bill_and_printing.domain.repository.charge_computations.IRateComponentCharge
import com.gte.meterreadingceneco.main_feature.domain.util.AppResources
import com.gte.meterreadingceneco.main_feature.domain.util.IAppResources
import com.gte.meterreadingceneco.main_feature.presentation.util.IMainHelperClass
import com.gte.meterreadingceneco.main_feature.presentation.util.MainClassHelper
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.highervoltage.HigherVoltageHelperClass
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.highervoltage.IHigherVoltageHelperClass
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.lowervoltage.ILowerVoltageHelper
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.lowervoltage.LowerVoltageHelperClass
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.netmetering.INetMeteringHelper
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.netmetering.NetMeteringHelper
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.regular.IRegularAccountHelper
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.regular.RegularAccountHelper
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class HelperClassModule {
    @Binds
    @Singleton
    abstract fun bindMainHelperClass(helper: MainClassHelper): IMainHelperClass

    @Binds
    @Singleton
    abstract fun bindAppResources(helper: AppResources): IAppResources
    @Binds
    @Singleton
    abstract fun bindRegularAccount(accountHelper: RegularAccountHelper) : IRegularAccountHelper
    @Binds
    @Singleton
    abstract fun bindNetMeteringAccount(accountHelper: NetMeteringHelper) : INetMeteringHelper
    @Binds
    @Singleton
    abstract fun bindResidentialReading(reading: ResidentialImpl) : IResidentialReading

    @Binds
    @Singleton
    abstract fun bindNetMeteringReading(netMeteringReading: NetMeteringImpl) : INetMeteringReading
    @Binds
    @Singleton
    abstract fun bindLowerVoltageReading(lowerVoltageReading: LowerVoltageImpl) : ILowerVoltage
    @Binds
    @Singleton
    abstract fun bindLVHelperClass(lvHelper: LowerVoltageHelperClass) : ILowerVoltageHelper
    @Binds
    @Singleton
    abstract fun bindHVHelperClass(hvHelper: HigherVoltageHelperClass) : IHigherVoltageHelperClass
    @Binds
    @Singleton
    abstract fun bindComponentChargeClass(componentChargeImpl: RateComponentChargeImpl) : IRateComponentCharge
    @Binds
    @Singleton
    abstract fun bindKwhUseClass(kwhUseImpl: KwhUseImpl) : IKwhUse
}