package com.gte.meterreadingceneco.main_feature.presentation.view.fragments

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.camerascanner.QRScanActivity
import com.gte.meterreadingceneco.databinding.FragmentHomeBinding
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.util.HelperClass
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.viewdetail.ViewDetailsActivity
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.AccountsViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private lateinit var binding:FragmentHomeBinding
    private var selectedRoute:String = ""
    private val routesViewModel: RoutesViewModel by activityViewModels()
    private val accountViewModel: AccountsViewModel by activityViewModels()


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentHomeBinding.bind(view)


        buttonSearch()
        prepareSpinnerData()
        prepareViewEvent()
    }

    private fun buttonSearch() {
        binding.btnHomeSearch.setOnClickListener {
            val textSearch = binding.txtSearchAccount.text.toString()
            if(textSearch.isEmpty()) {
                return@setOnClickListener
            }
            if(selectedRoute == "ALL") {
                lifecycleScope.launch(Dispatchers.IO) {
                    val account = accountViewModel.searchUsingSerialAndAccountId(textSearch)
                    lifecycleScope.launch(Dispatchers.Main) {
                        onSearchAccount(account)
                    }
                }
            }else{
                lifecycleScope.launch(Dispatchers.IO) {
                    val account = accountViewModel.searchUsingSerialAndAccountId(selectedRoute,textSearch)
                    lifecycleScope.launch(Dispatchers.Main) {
                        onSearchAccount(account)
                    }
                }
            }
        }
    }

    private fun prepareSpinnerData() {
        val list = ArrayList<String>()
        list.add("ALL")
        routesViewModel.getRoutesAssignment().observe(viewLifecycleOwner) {
            val routes = it.map { r -> r.toRoutesData() }
            for (item in routes) {
                list.add(item.RouteCode)
            }
        }

        val spinnerAdapter =
            activity?.let { ArrayAdapter(it, android.R.layout.simple_spinner_dropdown_item, list) }
        spinnerAdapter?.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.spinnerRoute.adapter = spinnerAdapter
        binding.spinnerRoute.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                selectedRoute = list[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }



    private fun prepareViewEvent(){
        binding.ivScanner.setOnClickListener {
            val intent = Intent(context, QRScanActivity::class.java)
            scanSerialActivityResult.launch(intent)
        }
    }

    private val scanSerialActivityResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        onScanResult(result)
    }
    private fun onScanResult(result: ActivityResult?){
        if (result != null) {
            if(RESULT_OK == result.resultCode) {
               val data = result.data
                val toneG = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                toneG.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200)
                if (data != null) {
                    binding.txtSearchAccount.setText(data.getStringExtra(ConstantData.SCAN_RESULT)!!)
                }
            }
        }
    }

    private fun onSearchAccount(account: Account?) {
        if(account == null) {
            Handler(Looper.getMainLooper()).post{
                Toast.makeText(requireContext(),"Not found in the record.",Toast.LENGTH_LONG).show()
            }
        }else{

            if(account.ReadingStatus == null) {
                HelperClass().startNewActivity(requireActivity(),account,true)
                Handler(Looper.getMainLooper()).postDelayed({binding.txtSearchAccount.setText("")},1000)
            }else{
                val ac = Gson().toJson(account)
                val intent = Intent(requireContext(), ViewDetailsActivity::class.java)
                intent.putExtra("account",ac)
                startActivity(intent)
                Handler(Looper.getMainLooper()).postDelayed({binding.txtSearchAccount.setText("")},1000)
            }
        }
    }
}
