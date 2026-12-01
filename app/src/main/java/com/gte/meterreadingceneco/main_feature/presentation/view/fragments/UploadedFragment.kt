package com.gte.meterreadingceneco.main_feature.presentation.view.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.UploadedFragmentBinding
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.util.IRouteListener
import com.gte.meterreadingceneco.main_feature.presentation.adapters.RouteAdapters
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.AccountListActivity
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class UploadedFragment : Fragment() {

    private lateinit var binding: UploadedFragmentBinding
    private val routesViewModel: RoutesViewModel by viewModels()

    private lateinit var mContext: Context

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.uploaded_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = UploadedFragmentBinding.bind(view)
        context?.let {
            mContext = it
        }

        uploadedFragmentRouteViews()
    }

    private fun uploadedFragmentRouteViews() {
        routesViewModel.getRoutesAssignment().observe(viewLifecycleOwner) {

            if (it.isNotEmpty()) {
                val routeList = it.map {
                        r -> r.toRoutesData()
                }
                val adapter = RouteAdapters(mContext)
                binding.lnrEmptyRouteUploadedView.visibility = View.GONE
                binding.recyclerRouteUploaded.visibility = View.VISIBLE
                adapter.setRoute(routeList,"", object : IRouteListener {
                    override fun onListener(route: Routes) {
                        val intent = Intent(mContext, AccountListActivity::class.java)
                        intent.putExtra("status", EnumClass.AccountEnumStatus.UPLOADED.toString())
                        intent.putExtra("routeNo",route.RouteCode)
                        startActivity(intent)
                    }
                })

                binding.recyclerRouteUploaded.setHasFixedSize(true)
                binding.recyclerRouteUploaded.layoutManager = LinearLayoutManager(context)
                binding.recyclerRouteUploaded.adapter = adapter
            } else {
                binding.recyclerRouteUploaded.visibility = View.GONE
            }
        }
    }
}
