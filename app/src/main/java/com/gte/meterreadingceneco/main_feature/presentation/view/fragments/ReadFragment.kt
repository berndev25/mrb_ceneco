package com.gte.meterreadingceneco.main_feature.presentation.view.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.FragmentRouteReadBinding
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.util.IRouteListener
import com.gte.meterreadingceneco.main_feature.presentation.adapters.RouteAdapters
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.AccountListActivity
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReadFragment : Fragment() {

    private lateinit var binding:FragmentRouteReadBinding
    private lateinit var mContext:Context
    private val routesViewModel: RoutesViewModel by viewModels()
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_route_read, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentRouteReadBinding.bind(view)
        context?.let {
            mContext = it
        }


        readFragmentRouteViews()
    }

    private fun readFragmentRouteViews() {
        routesViewModel.getRoutesAssignment().observe(viewLifecycleOwner) {
            if (it.isNotEmpty()) {
                val adapter = RouteAdapters(mContext)
                binding.lnrEmptyRouteReadView.visibility = View.GONE
                val routeList = it.map {
                        r -> r.toRoutesData()
                }
                adapter.setRoute(routeList,"", object : IRouteListener {
                    override fun onListener(route: Routes) {
                        val intent = Intent(mContext, AccountListActivity::class.java)
                        intent.putExtra("status", EnumClass.AccountEnumStatus.READ.toString())
                        intent.putExtra("routeNo",route.RouteCode)
                        startActivity(intent)
                    }
                })

                binding.recyclerRouteRead.apply {
                    setHasFixedSize(true)
                    setAdapter(adapter)
                    visibility = View.VISIBLE
                }
            } else {
                binding.recyclerRouteRead.visibility = View.GONE
                binding.lnrEmptyRouteReadView.visibility = View.VISIBLE
            }
        }
    }
}
