package com.gte.meterreadingceneco.analytics.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.snackbar.Snackbar
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.analytics.domain.data_model.FilterAnalyticModel
import com.gte.meterreadingceneco.analytics.domain.util.IFilterAnalytic
import com.gte.meterreadingceneco.analytics.presentation.viewmodel.AnalyticViewModel
import com.gte.meterreadingceneco.databinding.FragmentFilterAnalyticDialogBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FilterAnalyticDialogFragment : DialogFragment() {
    private lateinit var binding:FragmentFilterAnalyticDialogBinding
    private val viewModel: AnalyticViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyAlertDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_filter_analytic_dialog, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentFilterAnalyticDialogBinding.bind(view)

        binding.btnClear.setOnClickListener {
            binding.txtTownFilter.setText("")
            binding.txtRouteFilter.setText("")
            binding.txtReferenceFilter.setText("")
            binding.txtAccClassFilter.setText("")
            binding.txtSubClassFilter.setText("")
        }

        binding.btnFilter.setOnClickListener {
            val townText = binding.txtTownFilter.text.toString()
            val routeText = binding.txtRouteFilter.text.toString()
            val referenceText = binding.txtReferenceFilter.text.toString()
            val accClass = binding.txtAccClassFilter.text.toString()
            val subClass = binding.txtSubClassFilter.text.toString()
            val filterData = FilterAnalyticModel(townText,routeText,referenceText,accClass,subClass)
            if(viewModel.checkFilterIsValid(filterData)) {
                listener?.onFilterSelected(filterData)
                dismiss()
            }else{
             Snackbar.make(binding.btnFilter,"Invalid filter",Snackbar.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        var listener: IFilterAnalytic? = null
    }
}