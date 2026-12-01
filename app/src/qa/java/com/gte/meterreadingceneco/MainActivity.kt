package com.gte.meterreadingceneco

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.navigation.NavigationView
import com.gte.meterreadingceneco.change_password.domain.repository.IUpdatePasswordCallback
import com.gte.meterreadingceneco.change_password.presentation.UpdatePasswordViewModel
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.DateToday
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.core.util.MyAppLoader
import com.gte.meterreadingceneco.core.util.MyPreferences
import com.gte.meterreadingceneco.databinding.ActivityMainBinding
import com.gte.meterreadingceneco.found_meters.presentation.viewmodels.FoundViewModel
import com.gte.meterreadingceneco.main_feature.domain.repositories.IExportComputationRepository
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRateChargesRepository
import com.gte.meterreadingceneco.main_feature.domain.util.IAppResources
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import com.gte.meterreadingceneco.main_feature.presentation.util.HelperClass
import com.gte.meterreadingceneco.main_feature.presentation.util.IMainHelperClass
import com.gte.meterreadingceneco.main_feature.presentation.view.LoginActivity
import com.gte.meterreadingceneco.main_feature.presentation.view.PrinterConfigureActivity
import com.gte.meterreadingceneco.main_feature.presentation.view.fragments.DownloadFragment
import com.gte.meterreadingceneco.main_feature.presentation.view.fragments.dialogs.AutoSyncFragment
import com.gte.meterreadingceneco.main_feature.presentation.view.fragments.dialogs.SelectPrinterFragment
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.AccountsViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.ArrearsViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.AveragingViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.FieldRemarksViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.LifeLinePolicyViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.OMRTypeViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RateScheduleViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RateSegmentViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.SeniorPolicyViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.TownsViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.user.UserViewModel
import com.gte.meterreadingceneco.printer.datamax.domain.usecases.DatamaxPrinter
import com.gte.meterreadingceneco.printer.woosim.domain.usecase.MobilePrinter
import com.scottyab.rootbeer.RootBeer
import com.woosim.printer.WoosimCmd
import dagger.hilt.android.AndroidEntryPoint
import honeywell.printer.DocumentExPCL_LP
import honeywell.printer.ParametersExPCL_LP
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.File
import javax.inject.Inject

@Suppress("DEPRECATION")
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val TAG: String = "MainActivity"
    private lateinit var binding: ActivityMainBinding

    @Inject
    lateinit var preferences: MyPreferences
    @Inject
    lateinit var helperClass: IMainHelperClass
    @Inject
    lateinit var appResource: IAppResources
    private val helper = HelperClass()

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var appLoader: MyAppLoader

    private val routesViewModel: RoutesViewModel by viewModels()
    private val accountsViewModel: AccountsViewModel by viewModels()
    private val fieldRemarksViewModel: FieldRemarksViewModel by viewModels()
    private val rateScheduleViewModel: RateScheduleViewModel by viewModels()
    private val seniorPolicyViewModel: SeniorPolicyViewModel by viewModels()
    private val lifeLinePolicyViewModel: LifeLinePolicyViewModel by viewModels()
    private val townViewModel: TownsViewModel by viewModels()
    private val omrTypeViewModel: OMRTypeViewModel by viewModels()
    private val averagingViewModel: AveragingViewModel by viewModels()
    private val arrearsViewModel: ArrearsViewModel by viewModels()
    private val rateSegmentViewModel: RateSegmentViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()
    private val foundViewModel: FoundViewModel by viewModels()
    private val updatePasswordViewModel: UpdatePasswordViewModel by viewModels()

    @Inject
    lateinit var rateChargesRepository: IRateChargesRepository
    @Inject
    lateinit var exportChargeRepository: IExportComputationRepository

    private var alreadyConnectedPrinterCounter: Int = 0
    companion object {
        var isPrinterBlueToothConnected: Boolean = false
        var PRINTER_MAC: String = ""
    }


    private val PHONE_REQUEST_PERMISSION = 1000
    private lateinit var mMenu: Menu

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overridePendingTransition(R.anim.slide_left_in, R.anim.slide_left_out)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val toolbar: Toolbar = findViewById(R.id.toolbar_main)
        setSupportActionBar(toolbar)

        //MARK -- MAKE DATAMAX AS DEFAULT PRINTER
        val printerType = preferences.getPrefString(ConstantData.PRINTER_TYPE_INTENT)
        if (printerType.isNullOrBlank()) {
            preferences.savePrefString(
                ConstantData.PRINTER_TYPE_INTENT,
                EnumClass.PRINTER_TYPE.DATAMAX.toString()
            )
        }


        appLoader = MyAppLoader(this, resources)
        //MARK -- request device permission
        preparePermissions()

        lifecycleScope.launch(Dispatchers.IO) {
            val reader = userViewModel.getReader()
            reader?.let { r ->
                val routes = routesViewModel.getRouteByReaderId(r.ReaderId)
                if (routes.isEmpty()) {
                    lifecycleScope.launch(Dispatchers.Main) {
                        clearData()
                    }
                }
            } ?: kotlin.run {
                clearData()
            }
        }

        navigation()
        routesViewModel.getRoutesAssignment().observe(this) {
            val list = it.map { r ->
                r.toRoutesData()
            }

            if (list.isEmpty()) {
                lifecycleScope.launch(Dispatchers.Main) {
                    setReader(null)
                }
            } else {
                lifecycleScope.launch(Dispatchers.Main) {
                    setReader(list.first())
                }
            }
        }
    }

    override fun onStart() {
        val rootBeer = RootBeer(this)
        if (rootBeer.isRootedWithBusyBoxCheck) {
            val alertDialog = AlertDialog.Builder(this)
            alertDialog.setTitle("Detected Problem")
            alertDialog.setCancelable(false)
            alertDialog
                .setMessage("Sorry, cannot proceed because the device detected harmful.")
            alertDialog.show()
        }
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch(Dispatchers.IO) {
            val accounts = accountsViewModel.getAllUploadedAccounts()
            for(ac in accounts) {
                rateChargesRepository.deleteRateCharges(ac.AccountID!!)
            }
        }
    }

    private fun setReader(route: Routes?) {
        val header = binding.navView.getHeaderView(0)
        helperClass.setReaderDetail(header, route)
    }

    //region navigation
    private fun navigation() {
        //region NAV VIEW
        val drawerLayout: DrawerLayout = binding.drawerLayout
        val navView: NavigationView = binding.navView
        //val navController = findNavController(R.id.nav_host_fragment)
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.nav_home, R.id.nav_pending, R.id.nav_read, R.id.nav_printed,
                R.id.nav_uploaded, R.id.nav_notfound, R.id.nav_found, R.id.nav_upload,
                R.id.nav_download, R.id.nav_analytics,R.id.nav_error_upload,R.id.nav_update_password
            ), drawerLayout
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)
        navView.setNavigationItemSelectedListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            //val menuItem = mMenu.findItem(R.id.menu_bluetooth)
            //menuItem.isVisible = it.itemId != R.id.nav_analytics
            when (it.itemId) {
                R.id.nav_home_item -> navController.navigate(R.id.nav_home)
                R.id.nav_pending ->  navController.navigate(R.id.nav_pending)
                R.id.nav_read -> navController.navigate(R.id.nav_read)
                R.id.nav_printed -> navController.navigate(R.id.nav_printed)
                R.id.nav_uploaded -> navController.navigate(R.id.nav_uploaded)
                R.id.item_error_upload -> navController.navigate(R.id.nav_error_upload)
                R.id.nav_notfound -> navController.navigate(R.id.nav_notfound)
                R.id.nav_found -> navController.navigate(R.id.nav_found)
                R.id.nav_download -> navController.navigate(R.id.nav_download)
                R.id.nav_upload -> navController.navigate(R.id.nav_upload)
                R.id.nav_analytics -> navController.navigate(R.id.nav_analytics)

                //R.id.nav_rate_schedule -> navController.navigate(R.id.nav_rate_schedule)
                //R.id.nav_print_summary -> printSummary()
                R.id.nav_clear_data -> alertDialog(
                    "clear",
                    "Clear all data",
                    "If you are sure to clear all downloaded content please click yes button."
                )
                R.id.nav_logout -> alertDialog(
                    "logout",
                    "Logout",
                    "Are you sure you want to logout?"
                )
                R.id.read_file -> alertDialog(
                    "import db",
                    "Import Database",
                    "If you wish to continue your current data will be override by the exported file."
                )
                R.id.backup_reading -> exportDB()
                R.id.test_print -> printTest()
                R.id.select_printer -> {
                    val fra = SelectPrinterFragment()
                    fra.isCancelable = false
                    fra.show(supportFragmentManager, "SelectPrinterFragment")
                }

//                R.id.nav_rate_schedule -> {
//                    Log.e(TAG,"Show Rate Schedule")
//                }

//                R.id.configure_average -> {
//                    val dialog = ConfigureAveraging()
//                    dialog.isCancelable = false
//                    dialog.show(supportFragmentManager,"ConfigureAveraging")
//                }

                R.id.configure_syncing -> {
                    val dialog = AutoSyncFragment()
                    dialog.isCancelable = false
                    dialog.show(supportFragmentManager, "AutoSyncFragment")
                }

                R.id.item_update_password -> updatePassword(navController)
            }

            return@setNavigationItemSelectedListener true
        }
        //endregion
    }
    //endregion

    private fun hideFilterAnalyticsOption() {
        val menuItem = mMenu.findItem(R.id.menu_analytic_filter)
        menuItem.isVisible = false
        val bluetoothMenu = mMenu.findItem(R.id.menu_bluetooth)
        bluetoothMenu.isVisible = true
    }
    private fun hideBluetoothShowFilterAnalytics() {
        val filterMenu = mMenu.findItem(R.id.menu_analytic_filter)
        filterMenu.isVisible = true
        val bluetoothMenu = mMenu.findItem(R.id.menu_bluetooth)
        bluetoothMenu.isVisible = false
    }

    private fun updatePassword(navController: NavController) {
        updatePasswordViewModel.showUpdatePasswordDialog(this, object : IUpdatePasswordCallback {
            override fun onUpdatePassword(isConfirm: Boolean) {
                if(isConfirm) {
                    navController.navigate(R.id.nav_update_password)
                }
            }
        })
    }

    //region Configure Printer
    private fun configureWoosimPrinter() {
        val intent = Intent(this, PrinterConfigureActivity::class.java)
        val printerName = preferences.getPrefString(ConstantData.PRINTER_TYPE_INTENT).toString()
        intent.putExtra(ConstantData.PRINTER_TYPE_INTENT, printerName)
        activityResultPrinter.launch(intent)
    }

    private var activityResultPrinter =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            onPrinterConnectionResult(result)
        }

    private fun onPrinterConnectionResult(result: ActivityResult?) {
        if (result != null) {
            if (RESULT_OK == result.resultCode) {
                if (!isPrinterBlueToothConnected) {
                    configureWoosimPrinter()
                }
            }
        }
    }
    //endregion

    //region readExportDB
    private fun readExportDB() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
                intent.addCategory(Intent.CATEGORY_OPENABLE)
                intent.type = "application/*"
                activityResultReadExport.launch(intent)
            } else {
                Handler(Looper.getMainLooper()).post {
                    appLoader.showLoader()
                }
                val fileRoot = Environment.getExternalStorageDirectory()

                lifecycleScope.launch(Dispatchers.IO) {
                    val dirCreated = appResource.createDirectory(this@MainActivity, "ExportedDB")
                    if (dirCreated) {
                        val file = File(fileRoot.absolutePath + "/ExportedDB")
                        val fileName = appResource.getFileName(file, this@MainActivity)
                        val exportRead =
                            appResource.readDatabaseBelowSdk30(this@MainActivity, fileName, file)

                        if (exportRead) {
                            lifecycleScope.launch(Dispatchers.Main) {
                                appLoader.dismissLoader()
                                Toast.makeText(
                                    this@MainActivity,
                                    "Successfully reading exported db.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        } else {
                            lifecycleScope.launch(Dispatchers.Main) {
                                appLoader.dismissLoader()
                                Toast.makeText(
                                    this@MainActivity,
                                    "Sorry, No exported file found to your ExportedDB folder.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                }
            }
        } catch (e: java.lang.NullPointerException) {
            appLoader.dismissLoader()
            Toast.makeText(
                this@MainActivity,
                "Sorry, Cannot read the file",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {
            appLoader.dismissLoader()
            Toast.makeText(
                this@MainActivity,
                "Sorry, Cannot read the file",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    var activityResultReadExport =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            runOnUiThread {
                appLoader.showLoader()
            }

            writeExportDB(result)
        }

    private fun writeExportDB(result: ActivityResult?) {

        if (result!!.resultCode == RESULT_OK) {
            val intent = result.data
            if (intent == null) {
                Handler(Looper.getMainLooper()).post {
                    appLoader.dismissLoader()
                }
                return
            }
            lifecycleScope.launch(Dispatchers.IO) {
                this@MainActivity.deleteDatabase("mrbceneco.db")
            }

            intent.let { i ->
                lifecycleScope.launch(Dispatchers.IO) {
                    val exportRead = appResource.readDatabaseSdk30Up(i, this@MainActivity)
                    if (exportRead) {
                        lifecycleScope.launch(Dispatchers.Main) {
                            appLoader.dismissLoader()
                            Toast.makeText(
                                this@MainActivity,
                                "Successfully reading exported db.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } else {
                        lifecycleScope.launch(Dispatchers.Main) {
                            appLoader.dismissLoader()
                            Toast.makeText(
                                this@MainActivity,
                                "Sorry, No exported file found to your ExportedDB folder.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        } else {
            Handler(Looper.getMainLooper()).post {
                appLoader.dismissLoader()
            }
        }
    }
    //endregion

    //region alertDialog
    private fun alertDialog(tag: String, title: String, message: String) {
        val dialog = MaterialAlertDialogBuilder(this)
        dialog.setTitle(title)
        dialog.setMessage(message)
        dialog.setCancelable(false)
        dialog.setPositiveButton("Yes") { d, _ ->

            Handler(Looper.getMainLooper()).post {
                appLoader.showLoader()
            }

            when (tag) {
                "logout" -> {
                    lifecycleScope.launch(Dispatchers.IO) {
                        preferences.savePrefBoolean(ConstantData.ISLOGIN, false)
                        val userData = userViewModel.getUser()
                        userData?.let {
                            userViewModel.logoutUser(it.Token)
                        }
                    }

                    Handler(Looper.getMainLooper()).postDelayed({
                        appLoader.dismissLoader()
                        startActivity(Intent(this, LoginActivity::class.java))
                        finishAffinity()
                    }, 1000)
                }
                "import db" -> {
                    readExportDB()
                }
                else -> {
                    clearData()
                    Handler(Looper.getMainLooper()).postDelayed({
                        appLoader.dismissLoader()
                        Toast.makeText(this, "Cleared content", Toast.LENGTH_LONG).show()
                        val header = binding.navView.getHeaderView(0)
                        val tvHeaderName: TextView = header.findViewById(R.id.tv_reader_name)
                        val tvHeaderID: TextView = header.findViewById(R.id.tv_reader_id)
                        tvHeaderName.text = ""
                        tvHeaderID.text = ""
                        DownloadFragment.clearDataObserver.value = true
                    }, 4000)
                }
            }
            d.dismiss()
        }

        dialog.setNegativeButton("No", null)
        dialog.show()
    }
    //endregion

    private fun clearData() {
        lifecycleScope.launch(Dispatchers.IO) {
            rateChargesRepository.deleteRateCharges()
            rateChargesRepository.clearKeysRatesCharges()
            exportChargeRepository.deleteExportComputation()
            exportChargeRepository.clearKeysExportComputation()
        }
        accountsViewModel.clearAccountsTable()
        arrearsViewModel.clearTable()
        averagingViewModel.clearTable()
        routesViewModel.clearTable()
        seniorPolicyViewModel.clearTable()
        lifeLinePolicyViewModel.clearTable()
        townViewModel.clearTable()
        fieldRemarksViewModel.clearTable()
        rateScheduleViewModel.clearTable()
        rateSegmentViewModel.clearTable()
        omrTypeViewModel.clearTable()
        foundViewModel.deleteFoundMeter()
        foundViewModel.clearKeys()
        preferences.savePrefBoolean(ConstantData.ALLOW_AVERAGING, false)
        preferences.savePrefBoolean(ConstantData.ALLOW_AUTO_SYNC, false)
        preferences.savePrefBoolean(ConstantData.COMPLETE_DOWNLOAD, false)
    }

    //region OPTION MENU
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        mMenu = menu
        menuInflater.inflate(R.menu.main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_bluetooth -> {
                try {
                    if (!isPrinterBlueToothConnected) {
                        alreadyConnectedPrinterCounter = 0
                        configureWoosimPrinter()
                    } else{
                        alreadyConnectedPrinterCounter+=1
                        if(alreadyConnectedPrinterCounter > 1){
                            isPrinterBlueToothConnected = false
                        }

                        Toast.makeText(this, "Already connected", Toast.LENGTH_LONG).show()
                    }
                } catch (e: NullPointerException) {
                    Log.e("MainActivity", "InitializedPrinter: " + e.message)
                }
                super.onOptionsItemSelected(item)
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    //endregion


    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }

    //region preparePermissions
    private fun preparePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            helper.appPermission(this, PHONE_REQUEST_PERMISSION)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            PHONE_REQUEST_PERMISSION -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, "permission granted", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    //endregion

    //region Print Summary
    private fun printTest() {
        if (!isPrinterBlueToothConnected) {
            Toast.makeText(
                this,
                "Please connect your printer first, tap bluetooth icon on the top.",
                Toast.LENGTH_LONG
            ).show();
        } else {
            val printerType = preferences.getPrefString(ConstantData.PRINTER_TYPE_INTENT)
            if (printerType == EnumClass.PRINTER_TYPE.DATAMAX.toString()) {
                val datamaxPrinter = DatamaxPrinter.getInstance(this)
                val isSuccess = datamaxPrinter.blueToothConnect()
                if (isSuccess){
                    //datamaxPrinter.getFonts()
                    val printData: ByteArray
                    val docExPCL_LP = DocumentExPCL_LP(3)
                    val paramExPCL_LP = ParametersExPCL_LP()
                    val paramHeader = ParametersExPCL_LP()
                    paramHeader.fontIndex = 2
                    paramHeader.isBold = true
                    paramExPCL_LP.isBold = true
                    docExPCL_LP.writeText("            ${ConstantData.CENECO_TITLE}", paramExPCL_LP)
                    docExPCL_LP.writeText("      ${ConstantData.CENECO_ADDRES}", paramExPCL_LP)
                    docExPCL_LP.writeText("              ${ConstantData.CENECO_NUMBER}", paramExPCL_LP)
                    docExPCL_LP.writeText("")
                    docExPCL_LP.writeText("")
                    docExPCL_LP.writeText("")
                    docExPCL_LP.characterRemap = DocumentExPCL_LP.CharacterSetExPCL.PCLineDraw
                    //paramExPCL_LP.fontIndex = 5
                    docExPCL_LP.writeText(
                        "                ${ConstantData.SOA}                    ",
                        paramHeader
                    )
                    docExPCL_LP.writeText("")
                    docExPCL_LP.writeText("")
                    docExPCL_LP.writeText("")
                    printData = docExPCL_LP.documentData
                    runBlocking {
                        launch {
                            datamaxPrinter.printText(printData)
                        }
                    }
                }
            }else{
                val mobilePrinter = MobilePrinter.getInstance(this)
                mobilePrinter?.setMobilePrinter()
                mobilePrinter?.let { p ->
                    p.boldPrintText(
                        "CENTRAL NEGROS ELECTRIC COOPERATIVE, INC.",
                        WoosimCmd.ALIGN_CENTER
                    )
                    p.boldPrintText("(CENECO)", WoosimCmd.ALIGN_CENTER)
                    p.boldPrintText("STATEMENT OF ACCOUNT", WoosimCmd.ALIGN_CENTER)
                    p.boldPrintText("============================", WoosimCmd.ALIGN_LEFT)

                    p.boldPrintTextFont2("Account No: 00000000", WoosimCmd.ALIGN_LEFT, 3)
                    p.boldPrintTextFont2("Consumer Name", WoosimCmd.ALIGN_LEFT, 3)
                    p.printText("Consumer Address", WoosimCmd.ALIGN_LEFT)
                    p.printText("Meter No: M1111111", WoosimCmd.ALIGN_LEFT)
                    p.boldPrintText("============================", WoosimCmd.ALIGN_LEFT)
                }
            }
        }
    }
    //endregion

    //region EXPORT/BACK READING
    private fun exportDB() {
        Handler(Looper.getMainLooper()).post {
            appLoader.showLoader()
        }
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
            @SuppressLint("InlinedApi") val intent = Intent(Intent.ACTION_CREATE_DOCUMENT)
            intent.addCategory(Intent.CATEGORY_OPENABLE)
            intent.type = "application/x-sqlite3"
            val filename = "mrbceneco.db-" + DateToday().getDate()
            intent.putExtra(Intent.EXTRA_TITLE, filename)
            activityResultExportDB.launch(
                Intent.createChooser(
                    intent,
                    "Select folder, use sd card"
                )
            )
        } else {
            //check if sd card is available
            lifecycleScope.launch(Dispatchers.IO) {
                val exportDb = appResource.exportDatabaseBelowSDK30()
                if (exportDb) {
                    lifecycleScope.launch(Dispatchers.Main) {
                        appLoader.dismissLoader()
                        Toast.makeText(
                            this@MainActivity,
                            "Export data successfully",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    lifecycleScope.launch(Dispatchers.Main) {
                        appLoader.dismissLoader()
                        Toast.makeText(
                            this@MainActivity,
                            "Cannot export data, please try again.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    var activityResultExportDB =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            exportDBResult(result)
        }

    @SuppressLint("Recycle")
    private fun exportDBResult(result: ActivityResult?) {
        if (RESULT_OK == result!!.resultCode) {
            try {
                val d = result.data!!.data!!
                lifecycleScope.launch(Dispatchers.IO) {
                    val exportDb = appResource.exportDatabaseSDK30Up(this@MainActivity, d)
                    if (exportDb) {
                        lifecycleScope.launch(Dispatchers.Main) {
                            appLoader.dismissLoader()
                            Toast.makeText(
                                this@MainActivity,
                                "Export data successfully",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        lifecycleScope.launch(Dispatchers.Main) {
                            appLoader.dismissLoader()
                            Toast.makeText(
                                this@MainActivity,
                                "Cannot export data, please try again.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                //backUpDatabaseVM.exportDBResult(this,d,backUpDatabaseVM,lifecycleScope,appLoader,"",preferences)
            } catch (e: NullPointerException) {
                e.printStackTrace()
                Handler(Looper.getMainLooper()).post {
                    appLoader.dismissLoader()
                    Toast.makeText(
                        this,
                        "Sorry,unable to read output stream back up db uri, please contact your admin.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } else {
            Handler(Looper.getMainLooper()).post {
                appLoader.dismissLoader()
            }
        }
    }
    //endregion
}