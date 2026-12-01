package com.gte.meterreadingceneco.main_feature.presentation.view.accounts.highervoltage

import android.annotation.SuppressLint
import android.content.Intent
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
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.camerascanner.ScannerFragment
import com.gte.meterreadingceneco.core.util.*
import com.gte.meterreadingceneco.databinding.ActivityBigLoadAccountsBinding
import com.gte.meterreadingceneco.location.domain.usecase.LocationUseCase
import com.gte.meterreadingceneco.main_feature.domain.use_case.CycleReadingUseCase
import com.gte.meterreadingceneco.main_feature.domain.util.IAccountsListener
import com.gte.meterreadingceneco.main_feature.domain.util.ICycleReadingListener
import com.gte.meterreadingceneco.main_feature.domain.util.IScanListener
import com.gte.meterreadingceneco.main_feature.domain.util.ITextListener
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.FieldRemarks
import com.gte.meterreadingceneco.main_feature.presentation.util.FourDecimalPlaces
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.GoogleMapActivity
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.AccountsViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.AveragingViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.FieldRemarksViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.OMRTypeViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RateScheduleViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.user.UserViewModel
import com.mapswithme.maps.api.MWMPoint
import com.mapswithme.maps.api.MapsWithMeApi
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@Suppress("DEPRECATION")
@AndroidEntryPoint
class BigLoadAccountsActivity : AppCompatActivity(), IAccountsListener,
    ITextListener,IMeterScanResult {

    @Inject
    lateinit var hvHelperClass: IHigherVoltageHelperClass

    @Inject
    lateinit var myPreferences: MyPreferences
    @Inject lateinit var cycleReadingUseCase: CycleReadingUseCase
    @Inject
    lateinit var locationService: LocationUseCase//ILocationRepository
    val helperClass = FourDecimalPlaces()
    private val dateClassHelper = DateToday()

    private var isOvalType = false
    private var isStopMeter = false
    private var searchFor = "off"

    @SuppressLint("StaticFieldLeak")
    lateinit var binding: ActivityBigLoadAccountsBinding
    private val accountViewModel: AccountsViewModel by viewModels()
    val rateScheduleViewModel: RateScheduleViewModel by viewModels()
    private val fieldRemarksViewModel: FieldRemarksViewModel by viewModels()
    private val omrTypeViewModel: OMRTypeViewModel by viewModels()
    private val averagingViewModel: AveragingViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()
    private var mAccount: Account? = null
    lateinit var appLoader: MyAppLoader
    private var isChangeMeter: Boolean = false

    private var mLongitude = 0.00
    private var mLatitude = 0.00
    private var readingRemarksCode = ""
    private var remarksData: FieldRemarks? = null


    @SuppressLint("NewApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overridePendingTransition(R.anim.slide_left_in, R.anim.slide_left_out)
        binding = ActivityBigLoadAccountsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        helperClass.setUpActionBar(supportActionBar, "Higher Voltage Reading")

        val acc = helperClass.getIntentString(intent.extras, "account")
        mAccount = Gson().fromJson(acc, Account::class.java)

        lifecycleScope.launch(Dispatchers.IO) {
            userViewModel.userData = userViewModel.getUser()
        }

        mAccount?.let {
            hvHelperClass.populateToUI(binding, it)
            isChangeMeter = false
            binding.txtInputPrevFinalReading.visibility = View.GONE
            if (it.IsChangeMeter){
                if (it.PrevFinalReading == 0.0) {
                    binding.txtInputPrevFinalReading.visibility = View.VISIBLE
                }
                isChangeMeter = true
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

        appLoader = MyAppLoader(this, resources)
        myPreferences = MyPreferences.getInstance(this)

        binding.txtInputReadingLayout.editText?.addTextChangedListener(/* watcher = */
            TextWatcherListener(this)
        )

        clickButtonGenerate()
        getLocation()
        backPress()
        radioButtonEvent()
        prepareRemarks()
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

    //region BACK PRESS
    override fun onSupportNavigateUp(): Boolean {
        finish()
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_right_out)
        return true;
    }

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

    private fun prepareRemarks() {
        fieldRemarksViewModel.remarksListLive().observe(this) {
            val mapToFieldRemarks = it.map {
                    rm -> rm.toFieldRemark()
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

    //region RADIO BUTTON EVENT
    private fun radioButtonEvent() {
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

    //region prepareSearchBar
//    @RequiresApi(Build.VERSION_CODES.M)
//    private fun prepareSearchBar() {
//        /**MARK -- search bar event to search meter*/
//        val textColor = resources.getColor(R.color.seed,null)
//        val hintColor = resources.getColor(R.color.md_theme_light_outline,null)
//        HelperClass.searchBarTextTheme(binding.searchBar,hintColor,textColor)
//        HelperClass.searchBarHelper(binding.searchBar,object:
//            ISearchListener {
//            override fun onSearchListener(searchText: String) {
//                if(searchText.isNotEmpty()) {
//                    lifecycleScope.launch(Dispatchers.IO) {
//                        //accountViewModel.searchAccount(searchText,this@BigLoadAccountsActivity)
//                    }
//                }else{
//                    HigherVoltageHelperClass.displayDataToUI(binding,mAccount!!)
//                }
//            }
//        })
//    }
    //endregion

    //region clickButtonGenerate
    private fun clickButtonGenerate() {
        /**MARK -- button click to calculate reading and generate SOA*/
        binding.btnGenerate.setOnClickListener {
            try {
                mAccount?.let {

                    val readingText = binding.txtInputReadingLayout.editText?.text.toString()
                    val demandReading = binding.txtDemandReadingLayout.editText?.text.toString()
                    it.PresentReading = helperClass.decimalPlaces(readingText.toDouble(), false).toString()
                    var consumption = it.PresentReading!!.toDouble() - it.PrevReading
                    val isCycle = cycleReadingUseCase.isCycleReading(it.PrevReading,readingText.toDouble())
                    if(isCycle) {
                        //SHOW DIALOG MESSAGE
                        cycleReadingUseCase.showCycleDialogMessage(this,object:
                            ICycleReadingListener {
                            override fun isCycleListener(isCycle: Boolean) {
                                if(isCycle){
                                    val maxDigit = cycleReadingUseCase.getMeterMaxDigit(it.PrevReading)
                                    consumption = cycleReadingUseCase.getCycleConsumption(it.PrevReading,readingText.toDouble(),maxDigit)
                                    it.IsCycleReading = true
                                    proceedProcess(it, readingText, consumption, demandReading)
                                }else{
                                    val canProceed = preValidation(isChangeMeter,demandReading, readingText,it)
                                    if(!canProceed) return
                                    proceedProcess(it, readingText, consumption, demandReading)
                                }
                            }
                        })
                    } else {
                        val canProceed = preValidation(isChangeMeter,demandReading, readingText,it)
                        if(!canProceed) return@setOnClickListener
                        proceedProcess(it, readingText, consumption, demandReading)
                    }
                }
            } catch (e: NumberFormatException) {
                helperClass.showDialogMessage(
                    this@BigLoadAccountsActivity,
                    "Ops!!",
                    "Please double check your input reading because is not valid number."
                )
            }
        }
    }
    //endregion

    //region PROCEED PROCESS
    @SuppressLint("NewApi")
    private fun proceedProcess(it: Account, readingText:String, consumption: Double, demandReading:String) {
        it.Consumption = helperClass.decimalPlaces(consumption,false).toString()
        it.PresentDemandKWReading =
            helperClass.decimalPlaces(demandReading.toDouble(), false)
        DateToday().getDate()?.let { d ->
            it.DateRead = d
            val dueDate = DateClass().createDueDate(d)
            it.DueDate = dueDate
        }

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
                        account = it,
                        averagingViewModel = averagingViewModel,
                        readingRemarksCode = readingRemarksCode,
                        accountViewModel = accountViewModel,
                        helperClass = helperClass
                    )
                } else {

                    it.Remarks = readingRemarksCode
                    it.PresentDemandKWReading =
                        helperClass.decimalPlaces(demandReading.toDouble(),false)
                    it.PresentReading =
                        helperClass.decimalPlaces(readingText.toDouble(),false).toString()

                    it.ReadingStatus = EnumClass.AccountEnumStatus.FORVERIFICATION.toString()
                    lifecycleScope.launch(Dispatchers.IO) {
                        accountViewModel.updateAccount(it.toAccountEntity())
                    }
                    lifecycleScope.launch(Dispatchers.Main) {
                        prepareToLoadAccount()
                    }
                }
            },1000)
        }
    }
    //endregion

    //region prepare to load next account
    fun prepareToLoadAccount() {
        lifecycleScope.launch(Dispatchers.IO) {
            mAccount?.let { a ->
                val newAccount = accountViewModel.searchUnreadAccount(
                    a.RouteCode.toString(),
                    a.SequenceNo.toString().toInt()
                )

                Handler(Looper.getMainLooper()).postDelayed({
                    appLoader.dismissLoader()
                    newAccount?.let { ac ->
                        helperClass.startNewActivity(this@BigLoadAccountsActivity, ac, false)
                    } ?: finish()
                }, 1000)
            }
        }
    }
    //endregion

    //region scanMeterBarCode
    private fun scanMeterBarCode() {
        helperClass.scanMeterBarCode(this, object : IScanListener {
            override fun onScanListener(toScan: Boolean) {
                if (toScan) {
                    val fra = ScannerFragment()
                    ScannerFragment.callback = this@BigLoadAccountsActivity
                    fra.show(supportFragmentManager,"ScannerFragment")
                }
            }
        })
    }
    //endregion

    //region updateMeterSerialNumber
    private fun updateMeterSerialNumber(result: ActivityResult?) {
        if (result!!.resultCode == RESULT_OK) {
//            val serialNumber = helperClass.getSerialNumber(result.data)
//            binding.tvMeterSerial.text = serialNumber
        }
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

    //region alertForTaggingNotFound
    private fun alertForTaggingNotFound() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Tagging as not found.")
            .setMessage("Are you sure you want to tag this account as not found?")
            .setPositiveButton("Yes") { dialog, _ ->
                dialog.dismiss()
                mAccount?.let {
                    appLoader.showLoader()
                    it.ReadingStatus = EnumClass.AccountEnumStatus.NOTFOUND.toString()
                    it.Remarks = ConstantData.NOT_FOUND_REMARKS
                    dateClassHelper.getDate()?.let { d -> it.DateRead = d }
                    lifecycleScope.launch(Dispatchers.IO) {
                        accountViewModel.updateAccount(it.toAccountEntity())
                    }
                }

                prepareToLoadAccount()
            }
            .setNegativeButton("No", null)
            .show()
    }

    //endregion

    //region callback function
    override fun onSelectedAccounts(account: Account?) {
        mAccount = account
        account?.let {
            hvHelperClass.populateToUI(binding, it)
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