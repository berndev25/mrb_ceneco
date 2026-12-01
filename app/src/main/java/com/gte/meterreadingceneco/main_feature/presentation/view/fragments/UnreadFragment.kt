package com.gte.meterreadingceneco.main_feature.presentation.view.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.FragmentPendingBinding
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.util.IRouteListener
import com.gte.meterreadingceneco.main_feature.presentation.adapters.RouteAdapters
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.AccountListActivity
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class UnreadFragment : Fragment() {

    private val routesViewModel: RoutesViewModel by activityViewModels()

    private lateinit var binding: FragmentPendingBinding
    private lateinit var mContext: Context

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_pending, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentPendingBinding.bind(view)

        context?.let {
            mContext = it
        }

        displayRouteCode()
    }

    private fun displayRouteCode() {
        routesViewModel.getRoutesAssignment().observe(viewLifecycleOwner) {
            //Log.e("MRB","list: $it")
            if (it.isNotEmpty()) {
                binding.lnrEmptyPendingView.visibility = View.GONE
                binding.recyclerPending.visibility = View.VISIBLE
                val adapter = RouteAdapters(mContext)
                val routeList = it.map {
                    r -> r.toRoutesData()
                }
                adapter.setRoute(routeList,"for reading", object : IRouteListener {
                    override fun onListener(route: Routes) {
                        val intent = Intent(requireContext(), AccountListActivity::class.java)
                        intent.putExtra("status", EnumClass.AccountEnumStatus.UNREAD.toString())
                        intent.putExtra("routeNo",route.RouteCode)
                        startActivity(intent)
                    }
                })

                binding.recyclerPending.setHasFixedSize(true)
                binding.recyclerPending.layoutManager = LinearLayoutManager(context)
                binding.recyclerPending.adapter = adapter
            } else {
                binding.recyclerPending.visibility = View.GONE
                binding.lnrEmptyPendingView.visibility = View.VISIBLE
            }
        }
    }
}
