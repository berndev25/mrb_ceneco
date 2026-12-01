package com.gte.meterreadingceneco.analytics.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.gte.meterreadingceneco.analytics.domain.data_model.FilterAnalyticModel
import com.gte.meterreadingceneco.analytics.domain.usecase.AnalyticUseCase
import com.gte.meterreadingceneco.analytics.domain.util.AnalyticBarChartClass
import com.gte.meterreadingceneco.analytics.domain.util.BarChartClass
import com.gte.meterreadingceneco.analytics.domain.util.IAnalyticUtil
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AnalyticViewModel @Inject constructor(
    private val useCase: AnalyticUseCase,
    private val util:IAnalyticUtil,
    private val barChartClass: BarChartClass,
    private val analyticBarChartClass: AnalyticBarChartClass
) : ViewModel()
{
    suspend fun getAllAssignment(): List<Routes> {
        return useCase.getAllAssignment()
    }
    suspend fun getAllAccounts(): List<Account> {
        return useCase.getAllAccounts()
    }
    fun filterAnalytics(list:List<Account>,filterData:FilterAnalyticModel):List<Account> = util.filterAnalytics(list, filterData)
    fun checkFilterIsValid(data:FilterAnalyticModel): Boolean = util.checkValidFilter(data)
    fun setFirstChartFragmentEntries(list: ArrayList<Account>,foundMeterCount:Int): ArrayList<BarEntry> = analyticBarChartClass.setBarEntries(list,foundMeterCount)
    fun set2ndChartFragmentEntries(list: ArrayList<Account>,foundMeterCount:Int): ArrayList<BarEntry> = barChartClass.setBarEntries(list,foundMeterCount)
    fun setBarGradientColor(barDataSet: BarDataSet, startColor:String, endColor:String) = analyticBarChartClass.setBarGradientColor(barDataSet, startColor, endColor)
    fun setBarDataSet(barChart: BarChart, barDataSet: BarDataSet) = analyticBarChartClass.setBarDataSet(barChart, barDataSet)
    fun setBottomLabel(labels: List<String>,xAxisLabel: XAxis) = analyticBarChartClass.setBottomLabel(labels, xAxisLabel)
    fun getLabelName(entry:Float): String = analyticBarChartClass.getLabelName(entry)
}