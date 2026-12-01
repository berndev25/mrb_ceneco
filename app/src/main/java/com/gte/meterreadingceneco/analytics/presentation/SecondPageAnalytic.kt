package com.gte.meterreadingceneco.analytics.presentation

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.data.BarDataSet
import com.google.gson.Gson
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.analytics.domain.data_model.FilterAnalyticModel
import com.gte.meterreadingceneco.analytics.presentation.viewmodel.AnalyticViewModel
import com.gte.meterreadingceneco.databinding.FragmentSecondPageAnalyticBinding
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
private const val ARG_PARAM1 = "param1"

@AndroidEntryPoint
class SecondPageAnalytic : Fragment() {

    private lateinit var binding: FragmentSecondPageAnalyticBinding
    private val viewModel: AnalyticViewModel by activityViewModels()
    private var dataFilter: FilterAnalyticModel? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            val param = it.getString(ARG_PARAM1)
            param?.let { p ->
                dataFilter = Gson().fromJson(p,FilterAnalyticModel::class.java)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_second_page_analytic, container, false)
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentSecondPageAnalyticBinding.bind(view)
        setData()
    }

    private fun setData(){
        lifecycleScope.launch(Dispatchers.IO) {
            var accounts = viewModel.getAllAccounts()
            if (accounts.isNotEmpty()) {
                dataFilter?.let {
                    accounts = viewModel.filterAnalytics(accounts,it)
                }

                val values = viewModel.set2ndChartFragmentEntries(accounts as ArrayList<Account>,0)
                val barDataSet = BarDataSet(values,"")
                barDataSet.setDrawIcons(false)
                viewModel.setBarGradientColor(barDataSet,"#BC617A","#75C4AE")
                viewModel.setBarDataSet(binding.barChart,barDataSet)
                binding.barChart.setDrawGridBackground(false)
                val labels = listOf("","AC","RR","MR","NC")
                val xAxisLabel = binding.barChart.xAxis
                viewModel.setBottomLabel(labels,xAxisLabel)
            }
        }
    }
    companion object {
        @JvmStatic
        fun newInstance(param1: String) =
            SecondPageAnalytic().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                }
            }
    }
}