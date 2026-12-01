package com.gte.meterreadingceneco.analytics.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.analytics.domain.data_model.FilterAnalyticModel
import com.gte.meterreadingceneco.analytics.presentation.viewmodel.AnalyticViewModel
import com.gte.meterreadingceneco.databinding.FragmentFirstPageAnalyticBinding
import com.gte.meterreadingceneco.found_meters.presentation.viewmodels.FoundViewModel
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val ARG_PARAM1 = "param1"
@AndroidEntryPoint
class FirstPageAnalytic : Fragment() {
    private lateinit var binding: FragmentFirstPageAnalyticBinding
    private var dataFilter: FilterAnalyticModel? = null

    private val viewModel: AnalyticViewModel by activityViewModels()
    private val foundViewModel: FoundViewModel by activityViewModels()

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
        return inflater.inflate(R.layout.fragment_first_page_analytic, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding = FragmentFirstPageAnalyticBinding.bind(view)
        setData()
        super.onViewCreated(view, savedInstanceState)

        binding.barChart.setOnChartValueSelectedListener(object: OnChartValueSelectedListener {
            override fun onValueSelected(e: Entry?, h: Highlight?) {
                val ee = e!!.x
                val label = viewModel.getLabelName(ee)
                Snackbar.make(binding.barChart,label,Snackbar.LENGTH_LONG).show()
            }

            override fun onNothingSelected() {
            }
        })
    }

    private fun setData(){
        lifecycleScope.launch(Dispatchers.IO) {
            val foundMetersCount = foundViewModel.getFoundMetersCount()
            var accounts = viewModel.getAllAccounts()

            if (accounts.isNotEmpty()) {
                dataFilter?.let {
                    accounts = viewModel.filterAnalytics(accounts,it)
                }
                try {
                    val values = viewModel.setFirstChartFragmentEntries(accounts as ArrayList<Account>,foundMetersCount)
                    val barDataSet = BarDataSet(values,"RECORDS")
                    barDataSet.setDrawIcons(false)
                    viewModel.setBarGradientColor(barDataSet,"#BC617A","#75C4AE")
                    viewModel.setBarDataSet(binding.barChart,barDataSet)
                    binding.barChart.setDrawGridBackground(false)
                    val labels = listOf("","TR","PR","UR","ZC","FR","NFR")
                    val xAxisLabel = binding.barChart.xAxis
                    viewModel.setBottomLabel(labels,xAxisLabel)
                }catch (e:java.lang.NullPointerException){
                    e.printStackTrace()
                }
            }
        }
    }
    companion object {
        @JvmStatic
        fun newInstance(param1: String) =
            FirstPageAnalytic().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                }
            }
    }
}