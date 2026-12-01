package com.gte.meterreadingceneco.found_meters.presentation

import android.app.Activity
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.camerascanner.QRScanActivity
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.DateToday
import com.gte.meterreadingceneco.core.util.MyAppLoader
import com.gte.meterreadingceneco.databinding.FoundMetersDialogBinding
import com.gte.meterreadingceneco.found_meters.domain.FoundForm
import com.gte.meterreadingceneco.found_meters.domain.ValidateFoundForm
import com.gte.meterreadingceneco.found_meters.presentation.viewmodels.FoundViewModel
import com.gte.meterreadingceneco.location.domain.usecase.LocationUseCase
import com.gte.meterreadingceneco.main_feature.data.local.entity.FoundMetersEntity
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AddFoundFragment: DialogFragment() {


    private lateinit var binding:FoundMetersDialogBinding
    private lateinit var appLoader: MyAppLoader
    @Inject
    lateinit var validateForm: ValidateFoundForm
    @Inject
    lateinit var locationService : LocationUseCase
    private val foundMeterViewModel: FoundViewModel by activityViewModels()
    private val routesViewModel: RoutesViewModel by activityViewModels()

    private var routesList: List<Routes> = emptyList()
    private var selectedRoute:String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_NoTitleBar_Fullscreen)
        appLoader = MyAppLoader(requireContext(),resources)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.found_meters_dialog, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FoundMetersDialogBinding.bind(view)

        lifecycleScope.launch(Dispatchers.IO) {
            routesList = routesViewModel.getRoutes()
            lifecycleScope.launch(Dispatchers.Main) {
                var stringRouteArray: ArrayList<String> = ArrayList()
                routesList.mapIndexed { _, routes -> stringRouteArray.add(routes.RouteCode.toString().trim()) }
                val adapter = ArrayAdapter(requireContext(),R.layout.drop_down_text_view,stringRouteArray)
                binding.tvRouteCodeAuto.setAdapter(adapter)
            }
        }

        binding.tvRouteCodeAuto.setOnItemClickListener { _, _, position, _ ->
            selectedRoute = routesList[position].RouteCode
        }



        binding.ivDropdown.setOnClickListener {
            binding.tvRouteCodeAuto.showDropDown()
        }

        binding.tvClose.setOnClickListener {
            dismiss()
        }

        binding.btnCancelReading.setOnClickListener{
            //dialog!!.dismiss()
            binding.txtReading.editText?.setText("")
            binding.txtRemarks.editText?.setText("")
            binding.txtMeterBrand.editText?.setText("")
            binding.txtMeterSerial.editText?.setText("")
        }

        binding.ivScanner.setOnClickListener {
            val intent = Intent(context, QRScanActivity::class.java)
            scanSerialActivityResult.launch(intent)
        }

        binding.btnSaveReading.setOnClickListener {
            val inputtedReading = binding.txtReading.editText?.text.toString()
            val remarks = binding.txtRemarks.editText?.text.toString()
            val meterBrand = binding.txtMeterBrand.editText?.text.toString()
            val meterSerial = binding.txtMeterSerial.editText?.text.toString()

            appLoader.showLoader()

            val dataToValidate = FoundForm(
                meterBrand = meterBrand,
                meterSerial = meterSerial,
                inputtedReading = inputtedReading,
                remarks = remarks,
                routeCode = selectedRoute
            )

            val validateResult = validateForm.validateForm(dataToValidate)
            validateResult?.let { v ->
                if(!v.isValid) {
                    appLoader.dismissLoader()
                    Snackbar.make(binding.btnSaveReading,validateResult.message, Snackbar.LENGTH_LONG).show()
                    return@setOnClickListener
                }
            }

            val routes =
                routesList.firstOrNull { it.RouteCode.trim() == selectedRoute.trim() }

            lifecycleScope.launch(Dispatchers.IO) {
                locationService.getCurrentLocation()?.let { location ->
                    val dateRead = DateToday().getSystemDate(
                        ConstantData.DATE_PATTERN_4
                    )
                    val foundMeter = FoundMetersEntity(
                        0, ".",
                        meterSerial,
                        inputtedReading,
                        dateRead,
                        location.latitude.toString(),
                        location.longitude.toString(),
                        remarks,
                        0,
                        meterBrand,
                        downloadReference = routes?.ForDownloadReference ?: "" ,
                    )

                    lifecycleScope.launch(Dispatchers.IO) {
                        foundMeterViewModel.insertReading(foundMeter)
                    }

                    Handler(Looper.getMainLooper()).post {
                        appLoader.dismissLoader()
                        Toast.makeText(requireContext(),"Save reading.", Toast.LENGTH_LONG).show()
                        dismiss()
                    }

                } ?: kotlin.run {
                    Snackbar.make(binding.btnSaveReading,"Cannot get location, please check your location service.",
                        Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private val scanSerialActivityResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        onScanResult(result)
    }

    private fun onScanResult(result: ActivityResult?){
        if (result != null) {
            if(Activity.RESULT_OK == result.resultCode) {
                val data = result.data
                val toneG = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                toneG.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200)
                if (data != null) {
                    binding.txtMeterSerial.editText?.setText(data.getStringExtra(ConstantData.SCAN_RESULT)!!)
                }
            }
        }
    }
    companion object {

        @JvmStatic
        fun newInstance() =
            AddFoundFragment().apply {}
    }
}