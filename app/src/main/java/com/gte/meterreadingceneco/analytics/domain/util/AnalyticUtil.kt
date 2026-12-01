package com.gte.meterreadingceneco.analytics.domain.util

import com.gte.meterreadingceneco.analytics.domain.data_model.FilterAnalyticModel
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import javax.inject.Inject

class AnalyticUtil @Inject constructor(): IAnalyticUtil {

    //region filterAnalytics
    override fun filterAnalytics(
        list: List<Account>,
        filterData: FilterAnalyticModel
    ): List<Account> {
        var filterList: List<Account> = list

        if (filterData.Reference.isNotEmpty())
        {
            filterList = filterList.filter {
                it.ForDownloadReference.equals(filterData.Reference,true)
            }
        }

        if(filterData.RouteCode.isNotEmpty()) {
            filterList = filterList.filter {
                it.RouteCode.equals(filterData.RouteCode,true)
            }
        }

        if(filterData.Town.isNotEmpty()) {
            filterList = filterList.filter {
                it.TownCode.equals(filterData.Town,true)
            }
        }

        if(filterData.AccountClassification.isNotEmpty()){
            filterList = filterList.filter {
                it.AccountClassification!!.contains(filterData.AccountClassification,true)
            }
        }

        if (filterData.SubClassification.isNotEmpty()) {
            filterList = filterList.filter {
                it.SubClassification!!.contains(filterData.SubClassification,true)
            }
        }

        return filterList
    }
    //endregion

    override fun checkValidFilter(filterData: FilterAnalyticModel): Boolean {
        return !(filterData.Town.isEmpty() &&
                filterData.RouteCode.isEmpty() &&
                filterData.Reference.isEmpty() &&
                filterData.AccountClassification.isEmpty() &&
                filterData.SubClassification.isEmpty())
    }
}