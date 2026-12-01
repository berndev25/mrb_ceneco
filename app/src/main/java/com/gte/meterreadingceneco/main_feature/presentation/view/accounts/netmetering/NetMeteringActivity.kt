package com.gte.meterreadingceneco.main_feature.presentation.view.accounts.netmetering

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.Toast
import android.window.OnBackInvokedDispatcher
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.core.os.BuildCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.zxing.Result
import com.gte.meterreadingceneco.MainActivity
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.camera2Api.Camera2ApiActivity
import com.gte.meterreadingceneco.camerascanner.ScannerFragment
import com.gte.meterreadingceneco.core.SystemUtil
import com.gte.meterreadingceneco.core.util.*
import com.gte.meterreadingceneco.databinding.ActivityNetMeteringBinding
import com.gte.meterreadingceneco.location.domain.usecase.LocationUseCase
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadNotFound
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadReadingModel
import com.gte.meterreadingceneco.main_feature.domain.use_case.CycleReadingUseCase
import com.gte.meterreadingceneco.main_feature.domain.util.IAccountsListener
import com.gte.meterreadingceneco.main_feature.domain.util.ICycleReadingListener
import com.gte.meterreadingceneco.main_feature.domain.util.IScanListener
import com.gte.meterreadingceneco.main_feature.domain.util.ITextListener
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.FieldRemarks
import com.gte.meterreadingceneco.main_feature.presentation.util.FourDecimalPlaces
import com.gte.meterreadingceneco.main_feature.presentation.view.LoginActivity
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.GoogleMapActivity
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.*
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.reading.ReadingNetMeteringVM
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.user.UserViewModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxCodeModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxComponentModel
import com.gte.meterreadingceneco.tax_2306_2307.presentation.Tax2306And7ViewModel
import com.mapswithme.maps.api.MWMPoint
import com.mapswithme.maps.api.MapsWithMeApi
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * CHANGE METER FORMULA
 *  newConsumption = currentReading - initialReading
 *  prevConsumption = prevFinalReading - prevReading
 *  consumption = newConsumption + prevConsumption
 *  kwhUsed = consumption * multiplier + coreloss
 *
 *  NOT CHANGE METER
 *  consumption = currentReading - prevReading
 *  kwhUsed = consumption * multiplier + coreloss
 *
 * */

@Suppress("DEPRECATION", "DEPRECATION")
@AndroidEntryPoint
class NetMeteringActivity : AppCompatActivity(), IAccountsListener, ITextListener,IMeterScanResult {
    lateinit var binding: ActivityNetMeteringBinding

    @Inject
    lateinit var netMeteringHelper: INetMeteringHelper
    @Inject lateinit var systemUtil: SystemUtil

    @Inject
    lateinit var myPreferences: MyPreferences
    @Inject lateinit var cycleReadingUseCase: CycleReadingUseCase
    @Inject
    lateinit var locationService: LocationUseCase//ILocationRepository

    var isOvalType = false
    private var isStopMeter = false
    var readingRemarksCode = ""
    var remarksData: FieldRemarks? = null

    private val accountViewModel: AccountsViewModel by viewModels()
    private val routesViewModel: RoutesViewModel by viewModels()
    private val accountsViewModel: AccountsViewModel by viewModels()
    private val fieldRemarksViewModel: FieldRemarksViewModel by viewModels()
    private val rateScheduleViewModel: RateScheduleViewModel by viewModels()
    private val omrTypeViewModel: OMRTypeViewModel by viewModels()
    private val averagingViewModel: AveragingViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()
    private val readingNetMeteringVM: ReadingNetMeteringVM by viewModels()
    private val tax2306ViewModel: Tax2306And7ViewModel by viewModels()
    private val thresholdViewModel: ThresholdViewModel by viewModels()

    lateinit var appLoader: MyAppLoader
    private val helperClass = FourDecimalPlaces()
    private val dateClassHelper = DateToday()

    private var mAccount: Account? = null
    private var oldAccount: Account? = null

    private var mLongitude = 0.00
    private var mLatitude = 0.00
    var consumption: Double = 0.0
    var bitmap: Bitmap? = null

    var listTaxCode2306 : List<TaxCodeModel> = emptyList()
    var listTaxComponent2306: List<TaxComponentModel> = emptyList()

    @SuppressLint("NewApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNetMeteringBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        helperClass.setUpActionBar(supportActionBar, "Net Metering")
        val acc = helperClass.getIntentString(intent.extras, "account")
        mAccount = Gson().fromJson(acc, Account::class.java)
        mAccount?.let {
            netMeteringHelper.populateToUI(binding, it)
            readingNetMeteringVM.isChangeMeter = false
            binding.txtInputPrevFinalReading.visibility = View.GONE
            if(it.IsChangeMeter){
                if (it.PrevFinalReading == 0.0) {
                    binding.txtInputPrevFinalReading.visibility = View.VISIBLE
                }

                readingNetMeteringVM.isChangeMeter = true
            }


            lifecycleScope.launch(Dispatchers.IO) {
                routesViewModel.routeAssignment = routesViewModel.getRouteById(it.RouteRef)
                listTaxCode2306 = tax2306ViewModel.getTaxCode()
                listTaxComponent2306 = tax2306ViewModel.getTaxComponent()
            }

            it.AccountClassification?.let {
                    s ->
                //MARK --s is accclassification
                //ready the rates schedule
                it.Extra1?.let {
                        r ->
                    //MARK -- r is rate code
                    lifecycleScope.launch(Dispatchers.IO){
                        rateScheduleViewModel.rateSchedule = rateScheduleViewModel.getRateSchedule(r.trim(),s.trim())
                    }
                }
            }
        }

        lifecycleScope.launch(Dispatchers.IO) {
            userViewModel.userData = userViewModel.getUser()
        }
        lifecycleScope.launch(Dispatchers.IO) {
            omrTypeViewModel.omrRequestType = omrTypeViewModel.getOmrType()
        }



        appLoader = MyAppLoader(this, resources)
        getLocation()
        backPress()
        clickButtonGenerate()
        //prepareSearchBar()
        observeReadingGeneration()
        buttonEvents()


        binding.txtInputReadingLayout.editText?.addTextChangedListener(/* watcher = */
            TextWatcherListener(this)
        )
        prepareRemarks()
        checkUploadResponse()

        //TAKE PHOTO
        binding.btnTakePhoto.setOnClickListener {
            val timeToday = TimeToday()
            val fileName = timeToday.timeStamp()+"_"+mAccount!!.AccountID+".jpg"
            startActivity(Intent(this, Camera2ApiActivity::class.java).apply {
                putExtra(ConstantData.PHOTO_FILE_NAME_EXTRAS,fileName)
            })
        }
    }

    //region bottomNavigation

    @SuppressLint("MissingPermission")
    private fun getLocation() {
        lifecycleScope.launch(Dispatchers.IO) {
            locationService.getCurrentLocation()?.let {
                mLongitude = it.longitude
                mLatitude = it.latitude
            } ?: kotlin.run {
                Snackbar.make(binding.tvRemarks, "Unable to get location", Snackbar.LENGTH_LONG)
                    .show()
            }
        }
    }

    private fun prepareRemarks() {
        fieldRemarksViewModel.remarksListLive().observe(this) {
//            val list = it.map { rm ->
//                rm.toFieldRemark()
//            }
//            val remarks = ArrayList<String>()
//            if(list.isNotEmpty()){
//                remarks.add("No field remarks")
//            }
//            for(data in list) {
//                remarks.add(data.ReasonDesc)
//            }
            val mapToFieldRemarks = it.map {
                    rm -> rm.toFieldRemark()
            }

            val remarks = fieldRemarksViewModel.fieldRemarks(mapToFieldRemarks)
            val arrayAdapter = ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,remarks)
            binding.tvRemarks.setAdapter(arrayAdapter)
            binding.tvRemarks.setOnItemClickListener { parent, _, position, _ ->
                val selected = parent.getItemAtPosition(position).toString()
                if(selected == "No field remarks") {
                    remarksData = null
                    readingRemarksCode = ""
                }else {
                    remarksData = mapToFieldRemarks.firstOrNull { r ->
                        r.ReasonDesc == selected
                    }

                    remarksData?.let { d ->
                        readingRemarksCode = d.ReasonCode
                    }
                }
            }
        }
    }

    private fun buttonEvents() {
        val btnViewMap = findViewById<Button>(R.id.btn_view_location)
        val btnTagNotFound = findViewById<Button>(R.id.btn_tag_not_found)
        btnViewMap.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                mAccount?.let {
                    if(it.Longitude!!.isNotEmpty() && it.Latitude!!.isNotEmpty()) {
                        val mapIntent = Intent(this, GoogleMapActivity::class.java)
                        mapIntent.putExtra(ConstantData.CLIENT_NAME, it.ConsumerName)
                        mapIntent.putExtra(ConstantData.LONGITUDE, it.Longitude)
                        mapIntent.putExtra(ConstantData.LATITUDE, it.Latitude)
                        mapIntent.putExtra(ConstantData.CLIENT_ADDRESS, it.ConnectionAddress)
                        startActivity(mapIntent)
                    }else{
                        Toast.makeText(this,"Cannot map the location.",Toast.LENGTH_LONG).show()
                    }
                }
            } else {
                mAccount?.let {
                    var lat = 0.0
                    var lon = 0.0
                    it.Latitude?.let { l ->
                        lat = l.toDouble()
                    }
                    it.Longitude?.let { l ->
                        lon = l.toDouble()
                    }
                    val point = MWMPoint(lat, lon, it.ConsumerName)
                    MapsWithMeApi.showPointsOnMap(this, it.ConnectionAddress, point)
                }
            }
        }

        btnTagNotFound.setOnClickListener {
            alertForTaggingNotFound()
        }
    }
    //endregion

    //region alertForTaggingNotFound
    private fun alertForTaggingNotFound() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Tagging as not found.")
            .setMessage("Are you sure you want to tag this account as not found?")
            .setPositiveButton("Yes") { dialog, _ ->
                dialog.dismiss()
                mAccount?.let {
                    appLoader.showLoader()
                    DateToday().getDate()?.let { d -> it.DateRead = d }
                    it.ReadingStatus = EnumClass.AccountEnumStatus.NOTFOUND.toString()
                    it.Remarks = ConstantData.NOT_FOUND_REMARKS
                    lifecycleScope.launch(Dispatchers.IO) {
                        accountsViewModel.updateAccount(it.toAccountEntity())
                    }
                }

                prepareToLoadAccount()
            }
            .setNegativeButton("No", null)
            .show()
    }
    //endregion

    //region clickButtonGenerate
    private fun clickButtonGenerate() {
        /**MARK -- button click to calculate reading and generate SOA*/
        binding.btnGenerate.setOnClickListener {
            val readingText = binding.txtInputReadingLayout.editText?.text.toString()

            val canProceed2 = preValidation(
                readingText,
                readingNetMeteringVM,
                rateScheduleViewModel
            )
            if(!canProceed2) return@setOnClickListener

            try {
                mAccount?.let {
                    appLoader.showLoader()
                    lifecycleScope.launch(Dispatchers.IO) {
                        locationService.getCurrentLocation()?.let { location ->
                            mLongitude = location.longitude
                            mLatitude = location.latitude
                            it.Latitude = mLatitude.toString()
                            it.Longitude = mLongitude.toString()
                        }

                        Handler(Looper.getMainLooper()).postDelayed({
                            if (isStopMeter) {
                                stopMeter(
                                    it,
                                    averagingViewModel,
                                    readingNetMeteringVM,
                                    routesViewModel,
                                    accountsViewModel,
                                    helperClass,
                                    readingText
                                )

                                proceedProcess(it)
                            }
                            else {
                                val exportPresentReading =
                                    binding.txtPresExportReading.editText?.text.toString()

                                val canProceed3 = validateExportField(
                                    readingText,it,exportPresentReading
                                )
                                if(!canProceed3) return@postDelayed

                                if (it.IsChangeMeter) {
                                    val canProceed = changeMeter(
                                        it,
                                        helperClass,
                                        readingText
                                    )
                                    if(!canProceed) return@postDelayed
                                    proceedProcess(it)
                                } else {
                                    //CHECK IF CYCLE READING
                                    val isCycle = cycleReadingUseCase.isCycleReading(it.PrevReading,readingText.toDouble())
                                    if(isCycle) {
                                        //SHOW DIALOG MESSAGE
                                        cycleReadingUseCase.showCycleDialogMessage(this@NetMeteringActivity,object:
                                            ICycleReadingListener {
                                            override fun isCycleListener(isCycle: Boolean) {
                                                if(isCycle){
                                                    val maxDigit = cycleReadingUseCase.getMeterMaxDigit(it.PrevReading)
                                                    consumption = cycleReadingUseCase.getCycleConsumption(it.PrevReading,readingText.toDouble(),maxDigit)
                                                    it.IsCycleReading = true
                                                    it.PresentReading = helperClass.decimalPlaces(readingText.toDouble(), false).toString()
                                                    it.PresExportReading = helperClass.decimalPlaces(exportPresentReading.toDouble(), false)
                                                    thresholdChecking(it)
                                                    proceedProcess(it)
                                                }else{
                                                    val canProceed = regularMeter(
                                                        account = it,
                                                        helperClass = helperClass,
                                                        readingText = readingText,
                                                        exportPresentReading = exportPresentReading
                                                    )
                                                    if(!canProceed) return
                                                    thresholdChecking(it)
                                                    proceedProcess(it)
                                                }
                                            }
                                        })
                                    } else {
                                        val canProceed = regularMeter(
                                            account = it,
                                            helperClass = helperClass,
                                            readingText = readingText,
                                            exportPresentReading = exportPresentReading
                                        )
                                        if(!canProceed) return@postDelayed
                                        thresholdChecking(it)
                                        proceedProcess(it)
                                    }
                                }
                            }
                        },1000)
                    }
                }
            } catch (e: NumberFormatException) {
                appLoader.dismissLoader()
                helperClass.showDialogMessage(
                    this,
                    "Ops!!",
                    "Please double check your input reading because is not valid number."
                )
            }
        }
    }
    //endregion

    private fun thresholdChecking(it: Account) {
        thresholdViewModel.thresholdData?.let { t ->
            it.Notes2?.let { pc ->
                try {
                    val prevConsumption = pc.toDouble()
                    val higherThreshold =
                        thresholdViewModel.computeHigherThreshold(
                            t.ReadingHighthreshold.toDouble(),
                            prevConsumption
                        )
                    val lowerThreshold =
                        thresholdViewModel.computeLowerThreshold(
                            t.ReadingLowthreshold.toDouble(),
                            prevConsumption
                        )
                    if (consumption > higherThreshold) {
                        val message =
                            thresholdViewModel.getThresholdMessage(
                                consumption,
                                prevConsumption,
                                "higher"
                            )
                        Snackbar.make(
                            binding.btnGenerate,
                            message,
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                    if (consumption < lowerThreshold) {
                        val message =
                            thresholdViewModel.getThresholdMessage(
                                consumption,
                                prevConsumption,
                                "lower"
                            )
                        Snackbar.make(
                            binding.btnGenerate,
                            message,
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                } catch (e: NumberFormatException) {
                    e.printStackTrace()
                }
            }
        }
    }

    //region PROCEED PROCESS
    private fun proceedProcess(it: Account) {
        it.Remarks = readingRemarksCode
        it.Consumption =
            helperClass.decimalPlaces(consumption, false).toString()
        val exportConsumption =
            it.PresExportReading - it.PrevExportReading
        it.ExportConsumption =
            helperClass.decimalPlaces(exportConsumption, false)

        remarksData?.let { remark ->
            if (remark.HasGenerateBill) {
                readingNetMeteringVM.generateReading(
                    account = it,
                    routesViewModel = routesViewModel,
                    remarksData = remarksData
                )
            } else {
                lifecycleScope.launch(Dispatchers.IO) {
                    accountsViewModel.updateAccount(it.toAccountEntity())
                }
            }
        } ?: kotlin.run {
            readingNetMeteringVM.generateReading(
                account = it,
                routesViewModel = routesViewModel,
                remarksData = null
            )
        }
    }
    //endregion

    //region observeReadingGeneration
    @RequiresApi(Build.VERSION_CODES.O)
    private fun observeReadingGeneration() {

        accountsViewModel.apiStateProgress.observe(this) {
            when (it.statusState) {
                EnumClass.RESPONSE_STATUS.SUCCESS -> {
                    Handler(Looper.getMainLooper()).post {
                        if (it.message == "Record already exist." || it.message == "Invalid computed value for Consumption.") {
                            Snackbar.make(
                                binding.tvRemarks,
                                "Account already billed.",
                                Snackbar.LENGTH_LONG
                            ).show()
                        } else {
                            Snackbar.make(
                                binding.tvRemarks,
                                "Upload reading successfully",
                                Snackbar.LENGTH_LONG
                            ).show()
                        }
                    }
                }

                EnumClass.RESPONSE_STATUS.ERROR -> {
                    if (it.statusCode == ConstantData.UNAUTHORIZE_CODE) {
                        Handler(Looper.getMainLooper()).post {
                            val dialog = MaterialAlertDialogBuilder(this)
                            dialog.setTitle("Expire your authentication")
                            dialog.setMessage("You require to login, to renew your authentication.")
                            dialog.setCancelable(false)
                            dialog.setPositiveButton("Back to login") { d, _ ->
                                d.dismiss()
                                val intent = Intent(this, LoginActivity::class.java)
                                myPreferences.savePrefBoolean(ConstantData.ISLOGIN, false)
                                startActivity(intent)
                                finishAffinity()
                            }
                            dialog.setNegativeButton("No", null)
                            dialog.show()
                        }
                    } else {
                        Snackbar.make(
                            binding.tvRemarks,
                            "Upload reading successfully",
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                }
                else -> {}
            }
        }

        readingNetMeteringVM.generateReading.observe(this) {
            val printerName =
                myPreferences.getPrefString(ConstantData.PRINTER_TYPE_INTENT).toString()

            when (it.code) {
                ConstantData.SUCESS_CODE -> {
                    readingNetMeteringVM.billedAccount?.let { a ->
                        uploadReading()
                        if(MainActivity.isPrinterBlueToothConnected) {
                            readingNetMeteringVM.printReading(
                                account = a,
                                routesViewModel = routesViewModel,
                                remarksData = remarksData,
                                context = this,
                                printerName = printerName,
                                listTaxCode2306,
                                listTaxComponent2306
                            )
                        }else{
                            prepareToLoadAccount()
                        }
                    }
                }
                ConstantData.NO_RATE_SCHEDULE_CODE -> {
                    lifecycleScope.launch(Dispatchers.Main) {
                        appLoader.dismissLoader()
                        Snackbar.make(binding.tvRemarks,it.message,Snackbar.LENGTH_LONG).show()
                    }
                }
                else -> {
                    uploadReading()
                    Handler(Looper.getMainLooper()).postDelayed({
                        prepareToLoadAccount()
                    }, 1000)
                }
            }
        }

        readingNetMeteringVM.generateSoa.observe(this) {
            prepareToLoadAccount()
        }
    }
    //endregion

    //region uploadReading
    private fun uploadReading() {
        val isAllowed = myPreferences.getPrefBoolean(ConstantData.ALLOW_AUTO_SYNC)
        if (isAllowed) {
            // upload bill if auto sync is on
            if (NetworkChecker().isConnectedToNetwork(this)) {
                readingNetMeteringVM.billedAccount?.let { ac ->
                    val requestType =
                        helperClass.omrRequestType(ac, omrTypeViewModel.omrRequestType)
                    val readingStatusEnum =
                        when (ac.ReadingStatus) {
                            EnumClass.AccountEnumStatus.FORVERIFICATION.toString() -> {
                                EnumClass.AccountEnumStatus.FORVERIFICATION
                            }
                            EnumClass.AccountEnumStatus.READ.toString() -> {
                                EnumClass.AccountEnumStatus.READ
                            }
                            EnumClass.AccountEnumStatus.NOTFOUND.toString() -> {
                                EnumClass.AccountEnumStatus.NOTFOUND
                            }
                            else -> {
                                EnumClass.AccountEnumStatus.READ
                            }
                        }
                    userViewModel.userData?.let { user ->
                        if (ac.ReadingStatus != EnumClass.AccountEnumStatus.NOTFOUND.toString()) {
                            routesViewModel.routeAssignment?.let { r ->
                                val rateSched =
                                    rateScheduleViewModel.rateSchedule.firstOrNull()
                                rateSched?.let { sched ->
                                    var lat = ac.Latitude ?: "0.0"
                                    var longi = ac.Longitude ?: "0.0"
                                    if (lat.isEmpty()) {
                                        lat = "0.00"
                                    }
                                    if (longi.isEmpty()) {
                                        longi = "0.00"
                                    }
                                    val allowAverage =
                                        myPreferences.getPrefBoolean(ConstantData.ALLOW_AVERAGING)
                                    //change this if necessary request type,PrevFinalReading
                                    val kwhUsed =
                                        helperClass.decimalPlaces(
                                            ac.Consumption!!.toDouble() * ac.Multiplier + ac.Coreloss,
                                            false
                                        )
                                    val dateRead = dateClassHelper.formatDate(
                                        ConstantData.DATE_PATTERN_4,
                                        ConstantData.DATE_PATTERN_1,
                                        ac.DateRead.toString()
                                    )
                                    val reading = UploadReadingModel(
                                        ID = ac.pID,
                                        RequestType = requestType,
                                        ForDownloadReference = ac.ForDownloadReference.toString(),
                                        ReaderID = r.ReaderID,
                                        DateRead = dateRead,
                                        Duedate = ac.DueDate!!,
                                        AreaCode = ac.AreaCode.toString(),
                                        TownCode = ac.TownCode.toString(),
                                        RouteCode = ac.RouteCode.toString(),
                                        AccountID = ac.AccountID.toString(),
                                        BillMonth = r.BillMonth,
                                        PeriodFrom = sched.DateFrom,
                                        PeriodTo = sched.DateTo,
                                        DemandKW = ac.DemandKW,
                                        Consumption = ac.Consumption!!.toDouble(),
                                        TotalKwh = kwhUsed,
                                        PrevFinalReading = ac.PrevFinalReading,
                                        CurrentReading = ac.PresentReading!!.toDouble(),
                                        DemandKWReading = ac.PresentDemandKWReading,
                                        CurrentExportReading = ac.PresExportReading,
                                        ExportBillAmount = ac.ExportBill,
                                        ForAveraging = allowAverage,
                                        REC = ac.RecExport,
                                        Latitude = lat.toDouble(),
                                        Longitude = longi.toDouble(),
                                        ReasonCode = ac.Remarks ?: "",
                                        IsCycleReading = ac.IsCycleReading
                                    )

                                    accountsViewModel.upLoadReading(
                                        token = user.Token,
                                        data = reading,
                                        readingStatus = readingStatusEnum
                                    )
                                }
                            }
                        } else {
                            val notFoundAcc = UploadNotFound(
                                ID = ac.pID,
                                ac.ForDownloadReference!!,
                                ac.AccountID!!,
                                ac.ID,
                                ac.MeterSerialNo!!,
                                ac.Remarks!!,
                                ac.DateRead!!
                            )
                            accountsViewModel.uploadNotFound(
                                token = user.Token,
                                data = notFoundAcc
                            )
                        }
                    } ?: toastMessage("Sorry, no valid authentication, cannot proceed")
                }
            } else {
                toastMessage("No internet connection please check")
            }
        }
    }
    //endregion

    //region UPLOAD STATUS CHECKER
    private fun checkUploadResponse() {
        accountsViewModel.apiUploadState.observe(this){
            when(it.statusState) {
                EnumClass.RESPONSE_STATUS.SUCCESS -> {
                    toastMessage("Successfully uploaded")
                }
                EnumClass.RESPONSE_STATUS.ERROR -> {
                    toastMessage("Upload Failed: ${it.message}")
                }
                else -> {
                    toastMessage("Upload Failed: ${it.message}")
                }
            }
        }
    }
    //endregion

    //region prepare to load next account
    private fun prepareToLoadAccount() {
        lifecycleScope.launch(Dispatchers.IO) {
            mAccount?.let { a ->
                val newAccount = accountViewModel.searchUnreadAccount(
                    a.RouteCode.toString(),
                    a.SequenceNo.toString().toInt()
                )

                Handler(Looper.getMainLooper()).postDelayed({
                    appLoader.dismissLoader()
                    newAccount?.let { ac ->
                        helperClass.startNewActivity(this@NetMeteringActivity, ac, false)
                    } ?: finish()
                }, 1000)
            }
        }
    }
    //endregion

    fun toastMessage(message: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    //region BACK PRESS
    @SuppressLint("NewApi")
    @androidx.annotation.OptIn(BuildCompat.PrereleaseSdkCheck::class)
    private fun backPress() {
        if (BuildCompat.isAtLeastT()) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT
            ) {
                finish()
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_right_out);
            }
        } else {
            onBackPressedDispatcher.addCallback(
                this /* lifecycle owner */,
                object : OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                        finish()
                        overridePendingTransition(
                            R.anim.slide_in_right,
                            R.anim.slide_right_out
                        )
                    }
                })
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_right_out)
        return true;
    }
    //endregion

    //region prepareSearchBar
    @RequiresApi(Build.VERSION_CODES.M)
    private fun prepareSearchBar() {
        /**MARK -- search bar event to search meter*/
//        val textColor = resources.getColor(R.color.seed,null)
//        val hintColor = resources.getColor(R.color.md_theme_light_outline,null)
//        HelperClass.searchBarTextTheme(binding.searchBar,hintColor,textColor)
//        HelperClass.searchBarHelper(binding.searchBar,object:
//            ISearchListener {
//            override fun onSearchListener(searchText: String) {
//                if(searchText.isNotEmpty()) {
//                    //sample code to filter data inside the list
//                    //var fiterList = listCutom!!.filter { it.label != "" && it.value != ""}
//                    lifecycleScope.launch(Dispatchers.IO) {
//                        accountViewModel.searchAccount(searchText,this@NetMeteringActivity)
//                    }
//                }else{
//                    NetMeteringHelperClass.displayDataToUI(binding,mAccount!!)
//                }
//            }
//        })
    }
    //endregion

    //region scanMeterBarCode
    private fun scanMeterBarCode() {
        helperClass.scanMeterBarCode(this, object : IScanListener {
            override fun onScanListener(toScan: Boolean) {
                if (toScan) {
                    val fra = ScannerFragment()
                    ScannerFragment.callback = this@NetMeteringActivity
                    fra.show(supportFragmentManager,"ScannerFragment")
                }
            }
        })
    }
    //endregion

    //region onCreateOptionsMenu
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.reading_accounts_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_scanner -> scanMeterBarCode()
        }
        return super.onOptionsItemSelected(item)
    }
    //endregion

    fun showToast(message: String?) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    fun onCheckboxClicked(view: View) {
        val checked = (view as CheckBox).isChecked
        when (view.id) {
            R.id.cbx_oval_type -> {
                isOvalType = checked
            }
            R.id.cbx_stop_meter -> {
                isStopMeter = checked
            }
        }
    }

    //region call back
    override fun onSelectedAccounts(account: Account?) {
        mAccount = account
        account?.let {
            netMeteringHelper.populateToUI(binding, it)
        }
    }

    override fun onTextResponse(receive: Int) {
        if (isOvalType) {
            binding.txtInputReadingLayout.editText?.setSelection(receive)
        }
    }

    override fun onScanResult(data: Result?) {
        lifecycleScope.launch(Dispatchers.Main) {
            val serialNumber = helperClass.getSerialNumber(data)
            if(serialNumber != "No Captured Serial") {
                binding.tvMeterSerial.text = serialNumber
                mAccount?.MeterSerialNo = serialNumber
            }else{
                Snackbar.make(binding.tvRemarks,"No scanning result",Snackbar.LENGTH_LONG).show()
            }
        }
    }

    //endregion
}