package com.gte.meterreadingceneco.main_feature.presentation.view.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.PrintedFragmentBinding
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.util.IRouteListener
import com.gte.meterreadingceneco.main_feature.presentation.adapters.RouteAdapters
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.AccountListActivity
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PrintedFragment : Fragment() {

    private lateinit var binding: PrintedFragmentBinding
    private val routesViewModel: RoutesViewModel by viewModels()

    private lateinit var mContext: Context

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.printed_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = PrintedFragmentBinding.bind(view)
        context?.let {
            mContext = it
        }

        printedFragmentRouteViews()
    }

    private fun printedFragmentRouteViews() {
        routesViewModel.getRoutesAssignment().observe(viewLifecycleOwner) {

            if (it.isNotEmpty()) {
                val adapter = RouteAdapters(mContext)
                binding.lnrEmptyRoutePrintedView.visibility = View.GONE
                val routeList = it.map {
                        r -> r.toRoutesData()
                }
                adapter.setRoute(routeList,"", object : IRouteListener {
                    override fun onListener(route: Routes) {
                        val intent = Intent(mContext, AccountListActivity::class.java)
                        intent.putExtra("status", EnumClass.AccountEnumStatus.PRINTED.toString())
                        intent.putExtra("routeNo",route.RouteCode)
                        startActivity(intent)
                    }
                })

                binding.recyclerRoutePrinted.apply {
                    setHasFixedSize(true)
                    setAdapter(adapter)
                    visibility = View.VISIBLE
                }
            } else {
                binding.recyclerRoutePrinted.visibility = View.GONE
                binding.lnrEmptyRoutePrintedView.visibility = View.VISIBLE
            }
        }
    }
}
