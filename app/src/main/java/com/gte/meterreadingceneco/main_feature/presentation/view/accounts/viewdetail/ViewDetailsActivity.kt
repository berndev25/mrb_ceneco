package com.gte.meterreadingceneco.main_feature.presentation.view.accounts.viewdetail

import android.annotation.SuppressLint
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.window.OnBackInvokedDispatcher
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.core.os.BuildCompat
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.ActivityViewDetailsBinding
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.MyPreferences
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.util.HelperClass
import com.gte.meterreadingceneco.main_feature.presentation.util.StartActivityFromViewDetails
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.AccountsViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RateScheduleViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RateSegmentViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.reading.ReadingNetMeteringVM
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.reading.ReadingResidentialVM
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxCodeModel
import com.gte.meterreadingceneco.tax_2306_2307.domain.TaxComponentModel
import com.gte.meterreadingceneco.tax_2306_2307.presentation.Tax2306And7ViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject


/**MARK -- this activity is for viewing read,printed details
 * here has edit reading and reprinting soa*/

@Suppress("DEPRECATION")
@AndroidEntryPoint
class ViewDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityViewDetailsBinding
    private val readingResidentiaVM: ReadingResidentialVM by viewModels()
    private val readingNetResidentialVM: ReadingNetMeteringVM by viewModels()
    private val accountViewModel: AccountsViewModel by viewModels()
    private val routesViewModel: RoutesViewModel by viewModels()
    private val rateScheduleViewModel: RateScheduleViewModel by viewModels()
    private val rateSegmentViewModel: RateSegmentViewModel by viewModels()
    private val tax2306ViewModel: Tax2306And7ViewModel by viewModels()

    @Inject
    lateinit var myPreferences: MyPreferences

    private var account: Account? = null
    private val helperClass = HelperClass()
    var listTaxCode2306 : List<TaxCodeModel> = emptyList()
    var listTaxComponent2306: List<TaxComponentModel> = emptyList()
    @SuppressLint("SetTextI18n")
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        overridePendingTransition(R.anim.slide_left_in, R.anim.slide_left_out)
        setSupportActionBar(binding.toolbar)


        helperClass.setUpActionBar(supportActionBar, "Details")

        lifecycleScope.launch(Dispatchers.IO) {
            listTaxCode2306 = tax2306ViewModel.getTaxCode()
            listTaxComponent2306 = tax2306ViewModel.getTaxComponent()
        }

        myPreferences = MyPreferences.getInstance(this)

        val acc = helperClass.getIntentString(intent.extras, "account")
        account = Gson().fromJson(acc, Account::class.java)
        account?.let {
            binding.tvAccId.text = it.AccountID
            binding.tvMeterSerial.text = it.MeterSerialNo
            binding.tvAccName.text = it.ConsumerName
            binding.tvAddress.text = it.ConnectionAddress
            binding.tvClassification.text = it.SubClassification
            binding.tvMeterBrand.text = it.MeterBrand
            binding.tvCurrentReading.text = it.PresentReading.toString()
            binding.tvPrevReading.text = it.PrevReading.toString()
            binding.tvConsumption.text = it.Consumption.toString()
            val totalBill = if (it.TotalBillAmount == 0.00) {
                "0.00"
            } else {
                val billDec = helperClass.decimalPlaces(it.TotalBillAmount, true)
                helperClass.decimalFormat(billDec)
            }

            binding.tvBillAmount.text = totalBill
            binding.tvLocation.text = "${it.Latitude},${it.Longitude}"
        }

        account?.let {
            lifecycleScope.launch(Dispatchers.IO) {
                rateSegmentViewModel.rateSegment = rateSegmentViewModel.getSegment()
                //ready the route assignment
                routesViewModel.routeAssignment = routesViewModel.getRouteById(it.RouteRef)
            }
        }

        buttonClick()
        backPress()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_right_out)
        return true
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

    @RequiresApi(Build.VERSION_CODES.O)
    private fun buttonClick() {
        binding.editReading.setOnClickListener {
            //determine the account class
            account?.let { ac ->
                StartActivityFromViewDetails().startNewActivity(this, ac,false)
                finish()
            }
        }

        binding.generateSoa.setOnClickListener {
            account?.let { ac ->
                val printerName =
                    myPreferences.getPrefString(ConstantData.PRINTER_TYPE_INTENT).toString()
                if (ac.IsNetMetering) {
                    readingNetResidentialVM.printReading(
                        account = ac,
                        routesViewModel = routesViewModel,
                        remarksData = null,
                        context = this,
                        printerName = printerName,
                        listTaxCode2306,
                        listTaxComponent2306
                    )
                } else {
                    readingResidentiaVM.printReading(
                        account = ac,
                        routesViewModel = routesViewModel,
                        remarksData = null,
                        context = this,
                        printerName = printerName,
                        listTaxCode2306,
                        listTaxComponent2306
                    )
                }
            }
        }
    }
}