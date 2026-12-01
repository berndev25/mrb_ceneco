package com.gte.meterreadingceneco.analytics.presentation

import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.gson.Gson
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.analytics.domain.data_model.FilterAnalyticModel
import com.gte.meterreadingceneco.analytics.domain.util.IFilterAnalytic
import com.gte.meterreadingceneco.databinding.FragmentAnalyticsContainerBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AnalyticsContainerFragment : Fragment(),IFilterAnalytic {

    private lateinit var binding: FragmentAnalyticsContainerBinding
    private var dataFilter: FilterAnalyticModel? = null

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
        arguments?.let {}
    }

    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION")
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.analytic_filter_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }
    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION")
    override fun onPrepareOptionsMenu(menu: Menu) {
        val menuItem = menu.findItem(R.id.menu_bluetooth)
        menuItem.isVisible = false
        super.onPrepareOptionsMenu(menu)
    }
    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION")
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.menu_analytic_filter) {
            val fra = FilterAnalyticDialogFragment()
            //fra.isCancelable = false
            FilterAnalyticDialogFragment.listener = this@AnalyticsContainerFragment
            activity?.let {
                fra.show(
                    it.supportFragmentManager,
                    "FilterAnalyticDialogFragment"
                )
            }

            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_analytics_container, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding = FragmentAnalyticsContainerBinding.bind(view)
        prepareViewPagerAdapter()
        super.onViewCreated(view, savedInstanceState)
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            AnalyticsContainerFragment().apply {
                arguments = Bundle().apply {}
            }
    }

    private fun prepareViewPagerAdapter(){
        val ta = AnalyticFragmentAdapter(childFragmentManager,lifecycle,dataFilter)
        binding.viewPager.adapter = ta
        binding.tabLayout.addOnTabSelectedListener(object: TabLayout.OnTabSelectedListener{
            override fun onTabSelected(tab: TabLayout.Tab?) {
                if (tab != null) {
                    binding.viewPager.currentItem = tab.position
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }
        })

        binding.viewPager.registerOnPageChangeCallback(object: ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                binding.tabLayout.selectTab(binding.tabLayout.getTabAt(position))
            }
        })
    }

    private class AnalyticFragmentAdapter(fm: FragmentManager, lifeCycle: Lifecycle,val dataFilter: FilterAnalyticModel?):FragmentStateAdapter(fm,lifeCycle) {
        override fun getItemCount(): Int {
            return 1
        }

        override fun createFragment(position: Int): Fragment {
            var params = ""
            if(dataFilter != null) {
                params = Gson().toJson(dataFilter)
            }
            var fr:Fragment? = null
            when(position){
                0 -> {
                    fr = FirstPageAnalytic.newInstance(params)
                }

//                1 -> {
//                    fr = SecondPageAnalytic.newInstance(params)
//                }
            }

            return fr!!
        }
    }

    override fun onFilterSelected(data: FilterAnalyticModel) {
        dataFilter = data
        prepareViewPagerAdapter()
    }
}