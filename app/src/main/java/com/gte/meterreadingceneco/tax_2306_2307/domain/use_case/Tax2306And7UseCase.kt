package com.gte.meterreadingceneco.tax_2306_2307.domain.use_case

import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesChargeEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.presentation.util.FourDecimalPlaces
import com.gte.meterreadingceneco.tax_2306_2307.domain.Data2306And7
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxCodeModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxComponentModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.repository.ILocalTaxCodeRepository
import com.gte.meterreadingceneco.tax_2306_2307.domain.repository.ILocalTaxComponentRepository
import com.gte.meterreadingceneco.tax_2306_2307.domain.repository.IRemoteTaxCodeRepository
import com.gte.meterreadingceneco.tax_2306_2307.domain.repository.IRemoteTaxComponentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class Tax2306And7UseCase @Inject constructor(
    private val taxCodeRemoteRepo: IRemoteTaxCodeRepository,
    private val taxComponentRemoteRepo: IRemoteTaxComponentRepository,
    private val taxCodeLocalRepo: ILocalTaxCodeRepository,
    private val taxComponentRepository: ILocalTaxComponentRepository
)
{

    suspend fun fetchTaxCode(token:String): Flow<ApiResponse<Results>> = taxCodeRemoteRepo.fetchTaxCode(token)
    suspend fun fetchTaxComponent(token: String, pageNo:Int,pageSize: Int): Flow<ApiResponse<Results>>  = taxComponentRemoteRepo.fetchTaxComponent(token, pageNo, pageSize)
    suspend fun getTaxCode(isActive:Boolean,isIncludeSoa:Boolean): List<TaxCodeModel> = taxCodeLocalRepo.getTaxCode(isActive, isIncludeSoa)
    suspend fun getTaxComponent(): List<TaxComponentModel> = taxComponentRepository.getTaxComponent()

    fun constructed2306And7(
        rateCharges: List<RatesChargeEntity>,
        listTaxCode2306: List<TaxCodeModel>,
        listTaxComponent2306: List<TaxComponentModel>): List<Data2306And7>
    {
        val list:ArrayList<Data2306And7> = ArrayList()
        val fourDecimalPlaces = FourDecimalPlaces()

        for(taxCode in listTaxCode2306) {
            val taxComList = listTaxComponent2306.filter {
                it.Taxcode == taxCode.Taxcode
            }
            var amount2306 = 0.0
            for(taxCom in taxComList) {
                val rateCharge = rateCharges.firstOrNull { rate ->
                    rate.RateComponent == taxCom.RateComponent
                }
                rateCharge?.let {
                    amount2306 += it.ChargeAmount
                }
            }

            if(amount2306 != 0.0) {
                list.add(
                    Data2306And7(
                        taxCode.Taxcode,
                        fourDecimalPlaces.decimalPlaces(amount2306 * taxCode.Multiplier, false)
                    )
                )
            }
        }

        return list
    }
}