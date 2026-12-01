package com.gte.meterreadingceneco.main_feature.presentation.view.fragments

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.databinding.FragmentErrorUploadBinding
import com.gte.meterreadingceneco.main_feature.domain.util.IRouteListener
import com.gte.meterreadingceneco.main_feature.presentation.adapters.RouteAdapters
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.AccountListActivity
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ErrorUploadFragment : Fragment() {

    private lateinit var binding: FragmentErrorUploadBinding
    private val routesViewModel: RoutesViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_error_upload, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentErrorUploadBinding.bind(view)
        prepareData()
    }

    private fun prepareData() {
        routesViewModel.getRoutesAssignment().observe(viewLifecycleOwner) {

            if (it.isNotEmpty()) {
                val routeList = it.map {
                        r -> r.toRoutesData()
                }
                val adapter = RouteAdapters(requireContext())
                binding.lnrEmptyErrorUploadView.visibility = View.GONE
                binding.recyclerErrorUpload.visibility = View.VISIBLE
                adapter.setRoute(routeList,"", object : IRouteListener {
                    override fun onListener(route: Routes) {
                        val intent = Intent(requireContext(), AccountListActivity::class.java)
                        intent.putExtra("status", EnumClass.AccountEnumStatus.ERROR.toString())
                        intent.putExtra("routeNo",route.RouteCode)
                        startActivity(intent)
                    }
                })

                binding.recyclerErrorUpload.setHasFixedSize(true)
                binding.recyclerErrorUpload.layoutManager = LinearLayoutManager(context)
                binding.recyclerErrorUpload.adapter = adapter
            } else {
                binding.recyclerErrorUpload.visibility = View.GONE
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            ErrorUploadFragment().apply {

            }
    }
}