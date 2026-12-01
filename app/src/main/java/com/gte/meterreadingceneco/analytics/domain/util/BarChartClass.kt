package com.gte.meterreadingceneco.analytics.domain.util

import com.github.mikephil.charting.data.BarEntry
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import javax.inject.Inject

class BarChartClass @Inject constructor(): AnalyticBarChartClass() {
    override fun setBarEntries(list: ArrayList<Account>, foundMeterCount:Int): ArrayList<BarEntry> {
        val values:ArrayList<BarEntry> = ArrayList()

        values.add(BarEntry(1f,list.size.toFloat()))

        val rr = list.filter { it.ReadingStatus == EnumClass.AccountEnumStatus.PRINTED.toString()
                || it.ReadingStatus == EnumClass.AccountEnumStatus.READ.toString()}
        values.add(BarEntry(2f,rr.size.toFloat()))

        val mr = list.filter { it.ReadingStatus == EnumClass.AccountEnumStatus.NOTFOUND.toString() }
        values.add(BarEntry(3f,mr.size.toFloat()))

        val nc = list.filter { it.ReadingStatus == EnumClass.AccountEnumStatus.FOUND.toString() }
        values.add(BarEntry(4f,nc.size.toFloat()))

        return values
    }
}