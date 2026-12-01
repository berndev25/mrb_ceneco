package com.gte.meterreadingceneco.main_feature.presentation.view.fragments

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import dagger.hilt.android.AndroidEntryPoint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.NotFoundFragmentBinding
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.util.IRouteListener
import com.gte.meterreadingceneco.main_feature.presentation.adapters.RouteAdapters
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.AccountListActivity
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel

@AndroidEntryPoint
class NotFoundFragment : Fragment() {

    private lateinit var binding:NotFoundFragmentBinding
    private val routesViewModel: RoutesViewModel by activityViewModels()

    companion object {
        fun newInstance() = NotFoundFragment()
    }



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.not_found_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = NotFoundFragmentBinding.bind(view)

        displayRouteCode()
    }

    private fun displayRouteCode() {
        routesViewModel.getRoutesAssignment().observe(viewLifecycleOwner) {

            if (it.isNotEmpty()) {
                binding.lnrEmptyPendingView.visibility = View.GONE
                val adapter = RouteAdapters(requireContext())
                val routeList = it.map {
                        r -> r.toRoutesData()
                }
                adapter.setRoute(routeList,"Not Found", object : IRouteListener {
                    override fun onListener(route: Routes) {
                        val intent = Intent(requireContext(), AccountListActivity::class.java)
                        intent.putExtra("status", EnumClass.AccountEnumStatus.NOTFOUND.toString())
                        intent.putExtra("routeNo",route.RouteCode)
                        startActivity(intent)
                    }
                })

                binding.recyclerNotFound.apply {
                    setHasFixedSize(true)
                    setAdapter(adapter)
                    visibility = View.VISIBLE
                }
            } else {
                binding.recyclerNotFound.visibility = View.GONE
                binding.lnrEmptyPendingView.visibility = View.VISIBLE
            }
        }
    }
}
