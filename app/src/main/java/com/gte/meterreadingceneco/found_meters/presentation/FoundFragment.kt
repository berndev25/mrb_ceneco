package com.gte.meterreadingceneco.found_meters.presentation

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.*
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.core.util.*
import com.gte.meterreadingceneco.databinding.FoundFragmentBinding
import com.gte.meterreadingceneco.location.domain.usecase.LocationUseCase
import com.gte.meterreadingceneco.found_meters.presentation.viewmodels.FoundViewModel
import com.gte.meterreadingceneco.main_feature.data.local.entity.FoundMetersEntity
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadFoundModel
import com.gte.meterreadingceneco.main_feature.presentation.adapters.FoundAdapters
import com.gte.meterreadingceneco.main_feature.presentation.util.FourDecimalPlaces
import com.gte.meterreadingceneco.main_feature.presentation.util.HelperClass
import com.gte.meterreadingceneco.main_feature.presentation.util.LocationAlertMessage
import com.gte.meterreadingceneco.main_feature.presentation.view.LoginActivity
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.user.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FoundFragment : Fragment() {


    @SuppressLint("StaticFieldLeak")
    private lateinit var mContext: Context
    private lateinit var binding: FoundFragmentBinding
    @Inject
    lateinit var myPreferences: MyPreferences
    @Inject
    lateinit var locationService : LocationUseCase//ILocationRepository
    private lateinit var appLoader: MyAppLoader
    private var inputtedReading = ""
    private var remarks = ""
    private var meterSerial = ""
    private var meterBrand = ""
    private var isLocationEnabled = false
    private var dialog: AlertDialog? = null
    private var txtMeterSerial: TextInputLayout? = null
    private var notAuthorized = false
    private var responseCounter = 0
    private var mLongitude = 0.00
    private var mLatitude = 0.00

    private val helperClass = HelperClass()
    private val dateClass = DateClass()

    private val foundMeterViewModel: FoundViewModel by activityViewModels()
    private val userViewModel: UserViewModel by activityViewModels()
    @SuppressLint("MissingPermission")
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.found_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding = FoundFragmentBinding.bind(view)
        myPreferences = MyPreferences.getInstance(requireContext())
        appLoader = MyAppLoader(requireContext(),resources)

        lifecycleScope.launch(Dispatchers.IO) {
            userViewModel.userData = userViewModel.getUser()
        }

        getLocation()
        observeUpload()

        foundMeterViewModel.getReading().observe(viewLifecycleOwner) {

            val list = it.map { f -> f.toFoundMeter() }

            foundMeterViewModel.foundMeters = list
            if (it.isEmpty()) {
                binding.rtlParentEmpty.card.visibility = View.VISIBLE
                binding.rcyList.visibility = View.GONE
            } else {
                binding.rtlParentEmpty.card.visibility = View.GONE
                binding.rcyList.visibility = View.VISIBLE
                prepareAdapter(it)
            }
        }

        foundUserInteraction()
    }

    private fun observeUpload() {
        foundMeterViewModel.apiStateProgress.observe(viewLifecycleOwner) {
            when(it.statusState) {
                EnumClass.RESPONSE_STATUS.SUCCESS -> {
                    Handler(Looper.getMainLooper()).post{
                        if(it.message == "Record already exist." || it.message == "Invalid computed value for Consumption."){
                            appLoader.dismissLoader()
                            Snackbar.make(binding.btnAddReading,"Account already billed.",Snackbar.LENGTH_LONG).show()
                        }else{
                            if(foundMeterViewModel.foundMeters.size == foundMeterViewModel.uploadCount) {
                                appLoader.dismissLoader()
                                helperClass.showDialogMessage(requireContext(),"Response","Upload complete")
                            }
                        }
                    }
                }

                EnumClass.RESPONSE_STATUS.ERROR -> {
                    if(it.statusCode == ConstantData.UNAUTHORIZE_CODE) {
                        Handler(Looper.getMainLooper()).post{
                            appLoader.dismissLoader()
                            val dialog = MaterialAlertDialogBuilder(requireContext())
                            dialog.setTitle("Expire your authentication")
                            dialog.setMessage("You require to login, to renew your authentication.")
                            dialog.setCancelable(false)
                            dialog.setPositiveButton("Back to login") { d, _ ->
                                d.dismiss()
                                val intent = Intent(requireContext(), LoginActivity::class.java)
                                myPreferences.savePrefBoolean(ConstantData.ISLOGIN, false)
                                startActivity(intent)
                                requireActivity().finishAffinity()
                            }
                            dialog.setNegativeButton("No") {
                                    _, _ -> responseCounter = 0
                            }
                            dialog.show()
                        }
                    }else{
                        appLoader.dismissLoader()
                        Snackbar.make(binding.btnAddReading,"Something went wrong, please contact administrator.",Snackbar.LENGTH_LONG).show()
                    }
                }
                else -> {}
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getLocation(){
        lifecycleScope.launch(Dispatchers.IO) {
            locationService.getCurrentLocation()?.let {
                mLongitude = it.longitude
                mLatitude = it.latitude
            } ?: kotlin.run {
                Snackbar.make(binding.btnAddReading,"Unable to get location", Snackbar.LENGTH_LONG).show()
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
                    txtMeterSerial?.let {
                        it.editText?.setText(data.getStringExtra(ConstantData.SCAN_RESULT)!!)
                    }
                }
            }
        }
    }

    //region foundUserInteraction
    @SuppressLint("MissingPermission")
    private fun foundUserInteraction(){
        context?.let { mContext = it }

        //region ADD READING
        binding.btnAddReading.setOnClickListener {
            if(isLocationEnabled) {
                val frag = AddFoundFragment()
                activity?.let { it1 -> frag.show(it1.supportFragmentManager,"AddFoundFragment") }
            }else{
                LocationAlertMessage().showDialog("Enable location","Please need to enable location to capture coordinates.",requireContext())
            }
        }

        //endregion

        //region UPLOAD FOUND METER
        binding.btnUploadReading.setOnClickListener {

            if(!NetworkChecker().isConnectedToNetwork(requireContext())) {
                Toast.makeText(requireContext(),"No internet connection please check", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val listToUpload = foundMeterViewModel.foundMeters.filter {
                it.uploadStatus == 0
            }

            if(listToUpload.isNotEmpty()) {
                appLoader.showLoader()
            }else{
                Toast.makeText(requireContext(),"No data to upload this time.",Toast.LENGTH_LONG).show()
            }

            Handler(Looper.getMainLooper()).postDelayed({

                for(reading in listToUpload) {
                    if (notAuthorized){
                        break
                    }
                    userViewModel.userData?.let {
                        val dateRead = dateClass.formatDate(
                            ConstantData.DATE_PATTERN_4,
                            ConstantData.DATE_PATTERN_1,
                            reading.dateRead
                        )
                        val foundMeter = UploadFoundModel(
                            reading.meterSerialNo,
                            FourDecimalPlaces().decimalPlaces(reading.kwhUsed.toDouble(),false),
                            dateRead,
                            reading.remarks,
                            "${reading.latitude},${reading.longitude}",
                            reading.downloadReference
                        )
                        foundMeterViewModel.uploadFoundMeters(
                            foundMeter = foundMeter,
                            token = it.Token
                        )
                    } ?: kotlin.run {
                        Toast.makeText(
                            requireContext(),
                            "Sorry, no valid authentication, cannot proceed",
                            Toast.LENGTH_LONG
                        ).show()
                        appLoader.dismissLoader()
                    }
                }
            },1000)
        }
        //endregion

    }
    //endregion

    override fun onResume() {
        super.onResume()
        isLocationEnabled = locationService.isLocationEnabled(requireContext())
        if(!isLocationEnabled){
            LocationAlertMessage().showDialog("Enable location","Please need to enable location to capture coordinates.",requireContext())
        }else{
            isLocationEnabled = true
        }
    }

    private fun prepareAdapter(list: List<FoundMetersEntity>) {
        val adapter = FoundAdapters(requireContext())
        binding.rcyList.setHasFixedSize(true)
        binding.rcyList.adapter = adapter
        adapter.setAdapter(list)
    }
}
