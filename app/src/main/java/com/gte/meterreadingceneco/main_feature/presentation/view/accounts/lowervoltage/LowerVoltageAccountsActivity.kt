package com.gte.meterreadingceneco.main_feature.presentation.view.accounts.lowervoltage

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
import android.widget.*
import android.window.OnBackInvokedDispatcher
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResult
import androidx.activity.viewModels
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
import com.gte.meterreadingceneco.databinding.ActivityLowerVoltageAccountsBinding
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
import com.gte.meterreadingceneco.main_feature.presentation.util.HelperClass
import com.gte.meterreadingceneco.main_feature.presentation.view.LoginActivity
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.GoogleMapActivity
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.*
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.reading.ReadingLowerVoltageVM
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

@Suppress("DEPRECATION")
@AndroidEntryPoint
class LowerVoltageAccountsActivity : AppCompatActivity(), IAccountsListener, ITextListener,
    IMeterScanResult {

    private var isOvalType = false
    private var isStopMeter = false
    lateinit var binding: ActivityLowerVoltageAccountsBinding

    private val routesViewModel: RoutesViewModel by viewModels()
    private val accountsViewModel: AccountsViewModel by viewModels()
    private val fieldRemarksViewModel: FieldRemarksViewModel by viewModels()
    private val rateScheduleViewModel: RateScheduleViewModel by viewModels()
    private val omrTypeViewModel: OMRTypeViewModel by viewModels()
    private val averagingViewModel: AveragingViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()
    private val readingLowerVoltageVM: ReadingLowerVoltageVM by viewModels()
    private val tax2306ViewModel: Tax2306And7ViewModel by viewModels()
    private val thresholdViewModel: ThresholdViewModel by viewModels()
    private var mAccount: Account? = null
    lateinit var appLoader: MyAppLoader
    private val helperClass = HelperClass()
    private val dateClassHelper = DateToday()

    @Inject
    lateinit var lvAccountHelper: ILowerVoltageHelper

    @Inject
    lateinit var myPreferences: MyPreferences

    @Inject
    lateinit var locationService: LocationUseCase//ILocationRepository

    @Inject
    lateinit var systemUtil: SystemUtil

    @Inject
    lateinit var cycleReadingUseCase: CycleReadingUseCase
    var bitmap: Bitmap? = null
    var remarksData: FieldRemarks? = null
    var readingRemarksCode = ""
    private var mLongitude = 0.00
    private var mLatitude = 0.00
    var consumption: Double = 0.0

    var listTaxCode2306: List<TaxCodeModel> = emptyList()
    var listTaxComponent2306: List<TaxComponentModel> = emptyList()

    @SuppressLint("NewApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overridePendingTransition(R.anim.slide_left_in, R.anim.slide_left_out)
        binding = ActivityLowerVoltageAccountsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        helperClass.setUpActionBar(supportActionBar, "Lower Voltage Reading")

        binding.txtInputReadingLayout.editText?.addTextChangedListener(/* watcher = */
            TextWatcherListener(this)
        )

        lifecycleScope.launch(Dispatchers.IO) {
            userViewModel.userData = userViewModel.getUser()
            listTaxCode2306 = tax2306ViewModel.getTaxCode()
            listTaxComponent2306 = tax2306ViewModel.getTaxComponent()
        }

        val acc = helperClass.getIntentString(intent.extras, "account")
        mAccount = Gson().fromJson(acc, Account::class.java)
        appLoader = MyAppLoader(this, resources)


        lifecycleScope.launch(Dispatchers.IO) {
            userViewModel.userData = userViewModel.getUser()
        }

        mAccount?.let {
            lvAccountHelper.populateToUI(binding, it)
            readingLowerVoltageVM.isChangeMeter = false
            binding.txtInputPrevFinalReading.visibility = View.GONE
            if (it.IsChangeMeter) {
                if (it.PrevFinalReading == 0.0) {
                    binding.txtInputPrevFinalReading.visibility = View.VISIBLE
                }
                readingLowerVoltageVM.isChangeMeter = true
            }

            lifecycleScope.launch(Dispatchers.IO) {
                routesViewModel.routeAssignment = routesViewModel.getRouteById(it.RouteRef)
            }

            it.AccountClassification?.let { s ->
                //MARK --s is accclassification
                //ready the rates schedule
                it.Extra1?.let { r ->
                    //MARK -- r is rate code
                    lifecycleScope.launch(Dispatchers.IO) {
                        rateScheduleViewModel.rateSchedule =
                            rateScheduleViewModel.getRateSchedule(r.trim(), s.trim())
                    }
                }
            }
        }

        lifecycleScope.launch(Dispatchers.IO) {
            omrTypeViewModel.omrRequestType = omrTypeViewModel.getOmrType()
        }

        //TAKE PHOTO
        binding.btnTakePhoto.setOnClickListener {
            val timeToday = TimeToday()
            val fileName = timeToday.timeStamp() + "_" + mAccount!!.AccountID + ".jpg"
            startActivity(Intent(this, Camera2ApiActivity::class.java).apply {
                putExtra(ConstantData.PHOTO_FILE_NAME_EXTRAS, fileName)
            })
        }

        getLocation()
        backPress()
        clickButtonGenerate()
        observeReadingGeneration()
        bottomNavigation()
        prepareRemarks()
        checkUploadResponse()
    }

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
//            val remarks = ArrayList<String>()
//            val list = it.map { rm ->
//                rm.toFieldRemark()
//            }
//
//            if (list.isNotEmpty()) {
//                remarks.add("No field remarks")
//            }
//            for (data in list) {
//                remarks.add(data.ReasonDesc)
//            }
            val mapToFieldRemarks = it.map { rm ->
                rm.toFieldRemark()
            }

            val remarks = fieldRemarksViewModel.fieldRemarks(mapToFieldRemarks)
            val arrayAdapter =
                ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, remarks)
            binding.tvRemarks.setAdapter(arrayAdapter)
            binding.tvRemarks.setOnItemClickListener { parent, _, position, _ ->
                val selected = parent.getItemAtPosition(position).toString()
                if (selected == "No field remarks") {
                    remarksData = null
                    readingRemarksCode = ""
                } else {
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

    //region bottomNavigation
    private fun bottomNavigation() {
        val btnViewMap = findViewById<Button>(R.id.btn_view_location)
        val btnTagNotFound = findViewById<Button>(R.id.btn_tag_not_found)
        btnViewMap.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                mAccount?.let {
                    if (it.Longitude!!.isNotEmpty() && it.Latitude!!.isNotEmpty()) {
                        val mapIntent = Intent(this, GoogleMapActivity::class.java)
                        mapIntent.putExtra(ConstantData.CLIENT_NAME, it.ConsumerName)
                        mapIntent.putExtra(ConstantData.LONGITUDE, it.Longitude)
                        mapIntent.putExtra(ConstantData.LATITUDE, it.Latitude)
                        mapIntent.putExtra(ConstantData.CLIENT_ADDRESS, it.ConnectionAddress)
                        startActivity(mapIntent)
                    } else {
                        Toast.makeText(this, "Cannot map the location.", Toast.LENGTH_LONG).show()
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
                    dateClassHelper.getDate()?.let { d -> it.DateRead = d }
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

    //region onCreateOptionsMenu
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.reading_accounts_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_scanner -> scanMeterBarCode()
//            R.id.filter_serial_number -> searchFor = ConstantData.FILTERED_SERIAL_NO
//            R.id.filter_name -> searchFor = ConstantData.FILTERED_NAME
//            R.id.filter_account_id -> searchFor = ConstantData.FILTERED_ACC_ID
//            R.id.filter_sequence_number -> searchFor = ConstantData.FILTERED_SEQUENCE_NO
//            R.id.turn_off_filter -> searchFor = ConstantData.FILTERED_OFF
        }
        return super.onOptionsItemSelected(item)
    }
//endregion

    //region observeReadingGeneration
    @SuppressLint("NewApi")
    private fun observeReadingGeneration() {

        //region OBSERVE DURING UPLOAD READING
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
        //endregion

        //region OBSERVE DURING GENERATION AND PRINTING BILLS
        readingLowerVoltageVM.generateReading.observe(this) {
            val printerName =
                myPreferences.getPrefString(ConstantData.PRINTER_TYPE_INTENT).toString()
            Handler(Looper.getMainLooper()).post {
                appLoader.dismissLoader()
            }
            if (it) {
                readingLowerVoltageVM.billedAccount?.let { a ->
                    uploadReading()
                    if (MainActivity.isPrinterBlueToothConnected) {
                        readingLowerVoltageVM.printReading(
                            account = a,
                            routesViewModel = routesViewModel,
                            remarksData = remarksData,
                            context = this,
                            printerName = printerName,
                            listTaxCode2306,
                            listTaxComponent2306
                        )
                    } else {
                        prepareToLoadAccount()
                    }
                }
            } else {
                uploadReading()
                Handler(Looper.getMainLooper()).postDelayed({
                    prepareToLoadAccount()
                }, 1000)
            }
        }

        readingLowerVoltageVM.generateSoa.observe(this) {
            prepareToLoadAccount()
        }
        //endregion
    }
    //endregion

    //region uploadReading
    private fun uploadReading() {
        val isAllowed = myPreferences.getPrefBoolean(ConstantData.ALLOW_AUTO_SYNC)
        if (isAllowed) {
            if (NetworkChecker().isConnectedToNetwork(this)) {
                readingLowerVoltageVM.billedAccount?.let { ac ->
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
                        if (readingStatusEnum != EnumClass.AccountEnumStatus.NOTFOUND) {
                            routesViewModel.routeAssignment?.let { r ->
                                val rateSched = rateScheduleViewModel.rateSchedule.firstOrNull()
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
                                    val kwhUsed = helperClass.decimalPlaces(
                                        ac.Consumption!!.toDouble() * ac.Multiplier + ac.Coreloss,
                                        false
                                    )
                                    val dateRead = dateClassHelper.formatDate(
                                        ConstantData.DATE_PATTERN_4,
                                        ConstantData.DATE_PATTERN_1,
                                        ac.DateRead.toString()
                                    )
                                    val remarksCode = remarksData?.ReasonCode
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
                                        REC = 0.0,
                                        Latitude = lat.toDouble(),
                                        Longitude = longi.toDouble(),
                                        ReasonCode = remarksCode ?: "",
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
                                ac.pID,
                                ac.ForDownloadReference!!,
                                ac.AccountID!!,
                                ac.ID,
                                ac.MeterSerialNo!!,
                                ac.Remarks!!,
                                ac.DateRead!!
                            )
                            accountsViewModel.uploadNotFound(user.Token, notFoundAcc)
                        }
                    } ?: toastMessage("Sorry, no valid authentication, cannot proceed")
                }
            } else {
                toastMessage("No internet connection please check")
            }
        } else {
            prepareToLoadAccount()
        }
    }
    //endregion

    //region UPLOAD STATUS CHECKER
    private fun checkUploadResponse() {
        accountsViewModel.apiUploadState.observe(this) {
            when (it.statusState) {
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
                val newAccount = accountsViewModel.searchUnreadAccount(
                    a.RouteCode.toString(),
                    a.SequenceNo.toString().toInt()
                )

                Handler(Looper.getMainLooper()).postDelayed({
                    appLoader.dismissLoader()
                    newAccount?.let { ac ->
                        helperClass.startNewActivity(this@LowerVoltageAccountsActivity, ac, false)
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

    //region clickButtonGenerate
    private fun clickButtonGenerate() {
        /**MARK -- button click to calculate reading and generate SOA*/
        binding.btnGenerate.setOnClickListener {
            val readingText = binding.txtInputReadingLayout.editText?.text.toString()
            val canProceed2 = preValidation(
                readingText, readingLowerVoltageVM, rateScheduleViewModel
            )
            if (!canProceed2) return@setOnClickListener

            mAccount?.let {
                val fourDecimalPlace = FourDecimalPlaces()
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
                            //CHECK BOX STOP METER
                            //currently disabled
                            stopMeter(
                                account = it,
                                averagingViewModel = averagingViewModel,
                                readingLowerVoltageVM = readingLowerVoltageVM,
                                routesViewModel = routesViewModel,
                                accountsViewModel = accountsViewModel,
                                helperClass = fourDecimalPlace,
                                readingText = readingText
                            )
                            proceedProcess(it, fourDecimalPlace)
                        } else {

                            if (it.IsChangeMeter) {
                                val canProceed = changeMeter(
                                    account = it,
                                    helperClass = fourDecimalPlace,
                                    readingText = readingText
                                )
                                if (!canProceed) return@postDelayed
                                proceedProcess(it, fourDecimalPlace)
                            } else {
                                //CHECK IF CYCLE READING
                                val isCycle = cycleReadingUseCase.isCycleReading(
                                    it.PrevReading,
                                    readingText.toDouble()
                                )
                                if (isCycle) {
                                    //SHOW DIALOG MESSAGE
                                    cycleReadingUseCase.showCycleDialogMessage(this@LowerVoltageAccountsActivity,
                                        object :
                                            ICycleReadingListener {
                                            override fun isCycleListener(isCycle: Boolean) {
                                                if (isCycle) {
                                                    val maxDigit =
                                                        cycleReadingUseCase.getMeterMaxDigit(it.PrevReading)
                                                    consumption =
                                                        cycleReadingUseCase.getCycleConsumption(
                                                            it.PrevReading,
                                                            readingText.toDouble(),
                                                            maxDigit
                                                        )
                                                    it.IsCycleReading = true
                                                    it.PresentReading = helperClass.decimalPlaces(
                                                        readingText.toDouble(),
                                                        false
                                                    ).toString()
                                                    thresholdChecking(it)
                                                    proceedProcess(it, fourDecimalPlace)
                                                } else {
                                                    val canProceed = regularMeter(
                                                        account = it,
                                                        helperClass = fourDecimalPlace,
                                                        readingText = readingText
                                                    )
                                                    if (!canProceed) return
                                                    thresholdChecking(it)
                                                    proceedProcess(it, fourDecimalPlace)
                                                }
                                            }
                                        })
                                } else {
                                    val canProceed = regularMeter(
                                        account = it,
                                        helperClass = fourDecimalPlace,
                                        readingText = readingText
                                    )
                                    if (!canProceed) return@postDelayed
                                    thresholdChecking(it)
                                    proceedProcess(it, fourDecimalPlace)
                                }
                            }
                        }
                    }, 1000)
                }
            } ?: appLoader.dismissLoader()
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
    private fun proceedProcess(it: Account, fourDecimalPlace: FourDecimalPlaces) {
        it.Remarks = readingRemarksCode
        it.Consumption =
            fourDecimalPlace.decimalPlaces(consumption, false).toString()

        remarksData?.let { remark ->
            if (remark.HasGenerateBill) {
                readingLowerVoltageVM.generateReading(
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
            readingLowerVoltageVM.generateReading(
                account = it,
                routesViewModel = routesViewModel,
                remarksData = null
            )
        }
    }
    //endregion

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
                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_right_out);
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

    //region scanMeterBarCode
    private fun scanMeterBarCode() {
        helperClass.scanMeterBarCode(this, object : IScanListener {
            override fun onScanListener(toScan: Boolean) {
                if (toScan) {
                    val fra = ScannerFragment()
                    ScannerFragment.callback = this@LowerVoltageAccountsActivity
                    fra.show(supportFragmentManager, "ScannerFragment")
                }
            }
        })
    }
    //endregion

    //region onCheckboxClicked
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
//endregion

    private fun updateMeterSerialNumber(result: ActivityResult?) {
        if (result!!.resultCode == RESULT_OK) {
//            val serialNumber = helperClass.getSerialNumber(result.data)
//            binding.tvMeterSerial.text = serialNumber
        }
    }

    private fun showToast(message: String?) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    //region call back
    override fun onSelectedAccounts(account: Account?) {
        mAccount = account
        account?.let {
            lvAccountHelper.populateToUI(binding, it)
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
            if (serialNumber != "No Captured Serial") {
                binding.tvMeterSerial.text = serialNumber
                mAccount?.MeterSerialNo = serialNumber
            } else {
                Snackbar.make(binding.tvRemarks, "No scanning result", Snackbar.LENGTH_LONG).show()
            }
        }
    }
    //endregion

}