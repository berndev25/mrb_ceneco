package com.gte.meterreadingceneco.analytics.domain.util

import android.graphics.Color
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet
import com.github.mikephil.charting.model.GradientColor
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import javax.inject.Inject

open class AnalyticBarChartClass @Inject constructor() {
    open fun setBarEntries(list: ArrayList<Account>, foundMeterCount:Int): ArrayList<BarEntry> {
        val values:ArrayList<BarEntry> = ArrayList()
        values.add(BarEntry(1f,list.size.toFloat()))
        val pr = list.filter { it.ReadingStatus == EnumClass.AccountEnumStatus.PRINTED.toString() }
        values.add(BarEntry(2f,pr.size.toFloat()))
        val ur = list.filter { it.ReadingStatus == EnumClass.AccountEnumStatus.UNREAD.toString() }
        values.add(BarEntry(3f,ur.size.toFloat()))
        val zeroKwh = list.filter { it.ReadingStatus != EnumClass.AccountEnumStatus.UNREAD.toString() && it.Consumption!!.toDouble() == 0.0 }
        values.add(BarEntry(4f,zeroKwh.size.toFloat()))
        values.add(BarEntry(5f,foundMeterCount.toFloat()))
        val nf = list.filter { it.ReadingStatus == EnumClass.AccountEnumStatus.NOTFOUND.toString() }
        values.add(BarEntry(6f,nf.size.toFloat()))
        return values
    }
    fun setBarGradientColor(barDataSet: BarDataSet,startColor:String,endColor:String) {
        val gradientFills: ArrayList<GradientColor> = ArrayList()
        gradientFills.add(GradientColor(Color.parseColor(startColor), Color.parseColor(endColor)))
        barDataSet.gradientColors = gradientFills
    }
    fun setBarDataSet(barChart:BarChart,barDataSet: BarDataSet) {
        val dataSets:ArrayList<IBarDataSet> = ArrayList()
        dataSets.add(barDataSet)
        val barData = BarData(dataSets)
        barData.setValueTextSize(10f);
        barData.barWidth = 0.9f;
        barChart.data = barData
    }
    fun setBottomLabel(labels: List<String>,xAxisLabel: XAxis) {
        xAxisLabel.position = XAxis.XAxisPosition.BOTTOM
        xAxisLabel.valueFormatter = IndexAxisValueFormatter(labels)
        xAxisLabel.granularity = 1f
        xAxisLabel.isGranularityEnabled = true
    }
    fun getLabelName(entry: Float): String {
        return  when(entry.toDouble()) {
            1.00 -> {
                "TR : TOTAL RECORDS"
            }
            2.0 -> {
                "PR : PRINTED RECORDS"
            }
            3.0 -> {
                "UR : UNREAD RECORDS"
            }
            4.0 -> {
                "ZC : ZERO CONSUMPTION"
            }
            5.0 -> {
                "FR : FOUND RECORDS"
            }
            6.0 -> {
                "NFR : NOT FOUND RECORDS"
            }
            else -> {
                "NO RECORDS"
            }
        }
    }
}