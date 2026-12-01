package com.gte.meterreadingceneco.main_feature.presentation.view.fragments

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.core.UnAuthorizeAlertDialog
import com.gte.meterreadingceneco.core.interfaces.IAlertDialogCallback
import com.gte.meterreadingceneco.core.util.*
import com.gte.meterreadingceneco.databinding.DownloadFragmentBinding
import com.gte.meterreadingceneco.main_feature.presentation.util.*
import com.gte.meterreadingceneco.main_feature.presentation.view.LoginActivity
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.*
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.user.UserViewModel
import com.gte.meterreadingceneco.tax_2306_2307.presentation.Tax2306And7ViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint
class DownloadFragment : Fragment() {

    companion object {
        var clearDataObserver = MutableLiveData<Boolean>()
        fun newInstance() = DownloadFragment()
    }

    private val TAG = "DownloadFragment"
    lateinit var binding: DownloadFragmentBinding
    private val helperClass = HelperClass()
    lateinit var appLoader: MyAppLoader

    @Inject
    lateinit var myPreferences: MyPreferences
    @Inject
    lateinit var unAuthorizeAlertDialog: UnAuthorizeAlertDialog

    private val routesViewModel: RoutesViewModel by activityViewModels()
    private val accountsViewModel: AccountsViewModel by activityViewModels()
    private val userViewModel: UserViewModel by activityViewModels()
    private val fieldRemarksViewModel: FieldRemarksViewModel by activityViewModels()
    private val rateScheduleViewModel: RateScheduleViewModel by activityViewModels()
    private val seniorPolicyViewModel: SeniorPolicyViewModel by activityViewModels()
    private val lifeLinePolicyViewModel: LifeLinePolicyViewModel by activityViewModels()
    private val townViewModel: TownsViewModel by activityViewModels()
    private val omrTypeViewModel: OMRTypeViewModel by activityViewModels()
    private val averagingViewModel: AveragingViewModel by activityViewModels()
    private val arrearsViewModel: ArrearsViewModel by activityViewModels()
    private val rateSegmentViewModel: RateSegmentViewModel by activityViewModels()
    private val thresholdViewModel: ThresholdViewModel by activityViewModels()
    private val tax2306And7ViewModel: Tax2306And7ViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.download_fragment, container, false)
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = DownloadFragmentBinding.bind(view)


        appLoader = MyAppLoader(requireContext(), resources)

        lifecycleScope.launch(Dispatchers.IO) {
            //query token from local db
            userViewModel.userData = userViewModel.getUser()
        }

        //MARK -- main purpose of this observer when the user decide to clear data
        //     -- and to reset all progress counts
        clearDataObserver.observe(viewLifecycleOwner) {
            if (it) {
                routesViewModel.apiStateProgress
                resetButtonDownload()
                DownloadHelperClass.resetViewText(binding)
            }
        }

        clickDownloadButton()
        resetDownload()
        fireAllObserver()
    }

    override fun onStop() {
        super.onStop()
        routesViewModel.downloadStarted = false
        routesViewModel.isStartObserving = false
        DownloadHelperClass.resetViewText(binding)
        routesViewModel.apiStateProgress.value = null
        accountsViewModel.apiStateProgress.value = null
        fieldRemarksViewModel.apiStateProgress.value = null
        rateScheduleViewModel.apiStateProgress.value = null
        seniorPolicyViewModel.apiStateProgress.value = null
        lifeLinePolicyViewModel.apiStateProgress.value = null
        townViewModel.apiStateProgress.value = null
        omrTypeViewModel.apiStateProgress.value = null
        averagingViewModel.apiStateProgress.value = null
        arrearsViewModel.apiStateProgress.value = null
        rateSegmentViewModel.apiStateProgress.value = null
        thresholdViewModel.apiThresholdState.value = null
        tax2306And7ViewModel.taxCodeApiState.value = null
        tax2306And7ViewModel.taxComponentApiState.value = null
    }

    //region DOWNLOAD/OBSERVE RATE SEGMENT
    private fun downloadRateSegment() {
        userViewModel.userData?.let {
            rateSegmentViewModel.fetchRateSegment(it.Token)
        }
    }

    private fun observeRateSegment() {
        rateSegmentViewModel.apiStateProgress.observe(viewLifecycleOwner) {
            try {
                when (it.statusState) {
                    EnumClass.RESPONSE_STATUS.SUCCESS -> {
                        if (it.action == "fetchRateSegment") {
                            if (it.isFinish) {
                                routesViewModel.numberOfCompleted += 1
                                routesViewModel.downloadObserver.value = true
                            }
                        }
                    }

                    EnumClass.RESPONSE_STATUS.ERROR -> {
                        when (it.statusCode) {
                            ConstantData.UNAUTHORIZE_CODE -> {
                                kotlin.run {
                                    resetButtonDownload()
                                    tokenNotValid()
                                }
                            }
                            ConstantData.NO_CONNECTION_ERROR_CODE -> {
                                kotlin.run {
                                    helperClass.showDialogMessage(
                                        requireContext(),
                                        "Network problem",
                                        "Please check your internet connection."
                                    )
                                }
                            }
                            ConstantData.INTERNAL_ERROR_CODE -> {
                                kotlin.run {
                                    Snackbar.make(
                                        binding.downloadCard,
                                        it.message,
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }catch (e:java.lang.NullPointerException){
                e.printStackTrace()
            }
        }
    }
    //endregion

    //region OMR TYPE DOWNLOAD/OBSERVE
    private fun downloadOMRType() {
        if (omrTypeViewModel.omrRequestType.isEmpty()) {
            lifecycleScope.launch(Dispatchers.Main) {
                binding.tvOmrTypeProgress.visibility = View.VISIBLE
                binding.lblOmrType.visibility = View.VISIBLE
            }

            userViewModel.userData?.let {
                omrTypeViewModel.fetchOMRType(it.Token)
            }
        }
    }
    @SuppressLint("SetTextI18n")
    private fun observeOMRType() {
        omrTypeViewModel.apiStateProgress.observe(viewLifecycleOwner) {
            try {
                when (it.statusState) {
                    EnumClass.RESPONSE_STATUS.SUCCESS -> {
                        if (it.action == "fetchOMRType") {
                            binding.tvOmrTypeProgress.text =
                                omrTypeViewModel.omrTypePagesCompleted.toString()
                            if (it.isFinish) {
                                routesViewModel.numberOfCompleted += 1
                                routesViewModel.downloadObserver.value = true
                                binding.tvOmrTypeProgress.text =
                                    omrTypeViewModel.omrTypePagesCompleted.toString() + " complete"
                            }
                        }
                    }

                    EnumClass.RESPONSE_STATUS.ERROR -> {
                        when (it.statusCode) {
                            ConstantData.UNAUTHORIZE_CODE -> {
                                kotlin.run {
                                    resetButtonDownload()
                                    tokenNotValid()
                                }
                            }
                            ConstantData.NO_CONNECTION_ERROR_CODE -> {
                                kotlin.run {
                                    helperClass.showDialogMessage(
                                        requireContext(),
                                        "Network problem",
                                        "Please check your internet connection."
                                    )
                                }
                            }
                            ConstantData.INTERNAL_ERROR_CODE -> {
                                kotlin.run {
                                    Snackbar.make(
                                        binding.downloadCard,
                                        it.message,
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }catch (e:java.lang.NullPointerException){
                e.printStackTrace()
            }
        }
    }
    //endregion

    /**
     *  DOWNLOAD PROVINCE BELONG TO TOWN CODE
     *  FOR LOCAL CHARGE ADJUSTMENT
     *  ex. CALAMITY ON THAT AREA
     * */
    //region DOWNLOAD/OBSERVE TOWNS
    private fun downloadTown() {
        userViewModel.userData?.let {
            lifecycleScope.launch(Dispatchers.IO) {

                if(!routesViewModel.isFirstDownloadAssignment) {
                    var ctr = 0
                    for (route in routesViewModel.routesByAccountClassification) {
                        val town = townViewModel.getTowns(route.TownCode).firstOrNull()
                        if(town == null) {
                            ctr+=1
                            townViewModel.fetchTown(it.Token, 1, route.TownCode)
                        }
                    }
                    if(ctr == 0) {
                        routesViewModel.numberOfCompleted+=1
                    }
                }else{
                    val routes = routesViewModel.getRoutesGroupTownCode()
                    townViewModel.routesByTownCodeSize = routes.size
                    for (route in routes) {
                        townViewModel.fetchTown(it.Token, 1, route.TownCode)
                    }
                }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeTowns() {
        townViewModel.apiStateProgress.observe(viewLifecycleOwner) {
            try {
                when (it.statusState) {
                    EnumClass.RESPONSE_STATUS.SUCCESS -> {
                        if (it.action == "fetchTown") {
                            binding.tvDownloadTownProgress.text = townViewModel.pageCounter.toString()
                            if (it.isFinish) {
                                if (townViewModel.routesByTownCodeSize == townViewModel.townCountCompleted) {
                                    routesViewModel.numberOfCompleted += 1
                                    routesViewModel.downloadObserver.value = true
                                    binding.tvDownloadTownProgress.text =
                                        townViewModel.pageCounter.toString() + " complete"
                                }
                            }
                        }
                    }

                    EnumClass.RESPONSE_STATUS.ERROR -> {
                        when (it.statusCode) {
                            ConstantData.UNAUTHORIZE_CODE -> {
                                kotlin.run {
                                    resetButtonDownload()
                                    tokenNotValid()
                                }
                            }
                            ConstantData.NO_CONNECTION_ERROR_CODE -> {
                                kotlin.run {
                                    helperClass.showDialogMessage(
                                        requireContext(),
                                        "Network problem",
                                        "Please check your internet connection."
                                    )
                                }
                            }
                            ConstantData.INTERNAL_ERROR_CODE -> {
                                kotlin.run {
                                    Snackbar.make(
                                        binding.downloadCard,
                                        it.message,
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }catch (e:java.lang.NullPointerException){
                e.printStackTrace()
            }
        }
    }
    //endregion

    //region DOWNLOAD/OBSERVE LIFE LINE POLICY
    private fun downloadLifeLinePolicy() {
        userViewModel.userData?.let {
            //Extra1 is AccountClassification
            lifeLinePolicyViewModel.assignRoutesSize = rateScheduleViewModel.listRateScheduleGroupByAccClassification.size
            for (rateSched in rateScheduleViewModel.listRateScheduleGroupByAccClassification) {
                lifeLinePolicyViewModel.fetchPolicy(it.Token, 1, rateSched.AccountClassification.trim())
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeLifeLinePolicy() {
        lifeLinePolicyViewModel.apiStateProgress.observe(viewLifecycleOwner) {
            try {
                when (it.statusState) {
                    EnumClass.RESPONSE_STATUS.SUCCESS -> {
                        if (it.action == "fetchLifeLinePolicy") {
                            binding.tvDownloadLifelineProgress.text =
                                lifeLinePolicyViewModel.lifeLinePageNoDownloaded.toString()
                            if (it.isFinish) {
                                if (lifeLinePolicyViewModel.lifeLineDownloadComplete == lifeLinePolicyViewModel.assignRoutesSize) {
                                    routesViewModel.numberOfCompleted += 1
                                    routesViewModel.downloadObserver.value = true
                                    binding.tvDownloadLifelineProgress.text =
                                        lifeLinePolicyViewModel.lifeLinePageNoDownloaded.toString() + " complete."
                                }
                            }
                        }
                    }

                    EnumClass.RESPONSE_STATUS.ERROR -> {
                        when (it.statusCode) {
                            ConstantData.UNAUTHORIZE_CODE -> {
                                kotlin.run {
                                    tokenNotValid()
                                }
                            }
                            ConstantData.NO_CONNECTION_ERROR_CODE -> {
                                kotlin.run {
                                    helperClass.showDialogMessage(
                                        requireContext(),
                                        "Network problem",
                                        "Please check your internet connection."
                                    )
                                }
                            }
                            ConstantData.INTERNAL_ERROR_CODE -> {
                                kotlin.run {
                                    Snackbar.make(
                                        binding.downloadCard,
                                        it.message,
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }

                    else -> {}
                }
            }catch (e:java.lang.NullPointerException){
                e.printStackTrace()
            }

        }
    }
    //endregion

    //region DOWNLOAD SENIOR/OTHER POLICY
    private fun downloadPolicy() {
        seniorPolicyViewModel.assignRoutesSize = rateScheduleViewModel.listRateScheduleGroupByAccClassification.size
        userViewModel.userData?.let {
            for (rateSched in rateScheduleViewModel.listRateScheduleGroupByAccClassification) {
                seniorPolicyViewModel.fetchSeniorPolicy(
                    token = it.Token,
                    pageNo = 1,
                    rateSched.AccountClassification.trim()
                )
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeSeniorPolicy() {

        seniorPolicyViewModel.apiStateProgress.observe(viewLifecycleOwner) {
            try {
                when (it.statusState) {
                    EnumClass.RESPONSE_STATUS.SUCCESS -> {
                        if (it.action == "fetchSeniorPolicy") {
                            binding.tvDownloadSeniorPolicyProgress.text =
                                seniorPolicyViewModel.policyPageNoDownloaded.toString()
                            if (it.isFinish) {
                                if (seniorPolicyViewModel.policyDownloadComplete == seniorPolicyViewModel.assignRoutesSize) {
                                    routesViewModel.numberOfCompleted += 1
                                    routesViewModel.downloadObserver.value = true
                                    binding.tvDownloadSeniorPolicyProgress.text =
                                        seniorPolicyViewModel.policyPageNoDownloaded.toString() + " complete."
                                }
                            }
                        }
                    }

                    EnumClass.RESPONSE_STATUS.ERROR -> {
                        when (it.statusCode) {
                            ConstantData.UNAUTHORIZE_CODE -> {
                                kotlin.run {
                                    resetButtonDownload()
                                    tokenNotValid()
                                }
                            }
                            ConstantData.NO_CONNECTION_ERROR_CODE -> {
                                kotlin.run {
                                    helperClass.showDialogMessage(
                                        requireContext(),
                                        "Network problem",
                                        "Please check your internet connection."
                                    )
                                }
                            }
                            ConstantData.INTERNAL_ERROR_CODE -> {
                                kotlin.run {
                                    Snackbar.make(
                                        binding.downloadCard,
                                        it.message,
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }catch (e:java.lang.NullPointerException){
                e.printStackTrace()
            }
        }
    }
    //endregion

    //region ACCOUNT DOWNLOAD OBSERVE
    private fun downloadAccounts() {
        userViewModel.userData?.let {
            lifecycleScope.launch(Dispatchers.IO) {
                //routesViewModel.routesByAccountClassification
                val routes = routesViewModel.routesByAccountClassification
                accountsViewModel.routesAssignment = routes.size
                for (route in routes) {
                    accountsViewModel.downloadAccounts(
                        token = it.Token,
                        reference = route.ForDownloadReference,
                        routeId = route.pID,
                        pageNo = 1
                    )
                }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observedAccounts() {
        accountsViewModel.apiStateProgress.observe(viewLifecycleOwner) {
            try {
                when (it.statusState) {
                    EnumClass.RESPONSE_STATUS.SUCCESS -> {
                        if (it.action == "downloadAccounts") {
                            binding.progressBarDownload.progress = accountsViewModel.pageSizeDownloaded
                            binding.tvDownloadPercentage.text =
                                "${accountsViewModel.pageSizeDownloaded} of ${routesViewModel.totalAccounts}"

                            if (it.isFinish) {
                                if(accountsViewModel.routesAssignment == accountsViewModel.accountPerRouteDownload ) {
                                    routesViewModel.numberOfCompleted += 1
                                    routesViewModel.downloadObserver.value = true
                                    lifecycleScope.launch(Dispatchers.IO) {
                                        accountsViewModel.accounts = accountsViewModel.getAccountList()
                                        Handler(Looper.getMainLooper()).postDelayed({
                                            downloadAveraging()
                                            //downloadArrears()
                                        }, 800)
                                    }
                                }
                            }
                        }
                    }

                    EnumClass.RESPONSE_STATUS.ERROR -> {
                        appLoader.dismissLoader()
                        when (it.statusCode) {
                            ConstantData.UNAUTHORIZE_CODE -> {
                                kotlin.run {
                                    resetButtonDownload()
                                    appLoader.dismissLoader()
                                    tokenNotValid()
                                }
                            }
                            ConstantData.NO_CONNECTION_ERROR_CODE -> {
                                kotlin.run {
                                    appLoader.dismissLoader()
                                    helperClass.showDialogMessage(
                                        requireContext(),
                                        "Network problem",
                                        "Please check your internet connection."
                                    )
                                }
                            }
                            ConstantData.INTERNAL_ERROR_CODE -> {
                                kotlin.run {
                                    Snackbar.make(
                                        binding.downloadCard,
                                        it.message,
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }catch (e:java.lang.NullPointerException){
                e.printStackTrace()
            }
        }
    }
    //endregion

    //region DOWNLOAD/OBSERVE REMARKS
    private fun downloadRemarks() {
        userViewModel.userData?.let {
            fieldRemarksViewModel.fetchRemarks(it.Token)
        }
    }

    private fun observeRemarks() {
        //observed field remarks
        fieldRemarksViewModel.apiStateProgress.observe(viewLifecycleOwner) {
            try {
                when (it.statusState) {
                    EnumClass.RESPONSE_STATUS.SUCCESS -> {
                        if (it.isFinish && it.action == "fetchRemarks") {
                            routesViewModel.numberOfCompleted += 1
                            routesViewModel.downloadObserver.value = true
                        }
                    }

                    EnumClass.RESPONSE_STATUS.ERROR -> {
                        appLoader.dismissLoader()
                        when (it.statusCode) {
                            ConstantData.UNAUTHORIZE_CODE -> {
                                kotlin.run {
                                    resetButtonDownload()
                                    appLoader.dismissLoader()
                                    tokenNotValid()
                                }
                            }
                            ConstantData.NO_CONNECTION_ERROR_CODE -> {
                                kotlin.run {
                                    appLoader.dismissLoader()
                                    helperClass.showDialogMessage(
                                        requireContext(),
                                        "Network problem",
                                        "Please check your internet connection."
                                    )
                                }
                            }
                            ConstantData.INTERNAL_ERROR_CODE -> {
                                kotlin.run {
                                    Snackbar.make(
                                        binding.downloadCard,
                                        "Remarks: ${it.message}",
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }catch (e:java.lang.NullPointerException){
                e.printStackTrace()
            }
        }
    }
    //endregion

    //region RATE SCHEDULE DOWNLOAD
    private fun downloadRateSchedule() {
        rateScheduleViewModel.totalAssignRoutes = routesViewModel.routesByAccountClassification.size
        userViewModel.userData?.let {
            val route = routesViewModel.routesByAccountClassification.firstOrNull()
            //DOWNLOAD ALL RATE SCHEDULE
            route?.let {r ->
                rateScheduleViewModel.fetchRateSchedule(it.Token, 1, "", r.BillMonth)
            }

            //Log.e("MRB","list: ${routesViewModel.routesByAccountClassification.size}")
//            for (route in routesViewModel.routesByAccountClassification) {
//                //extra1 is AccountClass
//                val strAccountClass = route.Extra1.split(";")
//                for (a in strAccountClass) {
//
//                }
//            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeRateSchedule() {
        rateScheduleViewModel.apiStateProgress.observe(viewLifecycleOwner) {
            try {
                when (it.statusState) {
                    EnumClass.RESPONSE_STATUS.SUCCESS -> {
                        if (it.action == "fetchRateSchedule") {
                            binding.tvDownloadRatesProgress.text =
                                rateScheduleViewModel.pageSizeDownloaded.toString()
                            if (it.isFinish) {
                                routesViewModel.numberOfCompleted += 1
                                routesViewModel.downloadObserver.value = true
                                binding.tvDownloadRatesProgress.text =
                                    rateScheduleViewModel.pageSizeDownloaded.toString() + " complete."
                                lifecycleScope.launch(Dispatchers.IO) {
                                    rateScheduleViewModel.listRateScheduleGroupByAccClassification = rateScheduleViewModel.getRateScheduleGroupByAccClassification()
                                    delay(1000)
                                    downloadPolicy()
                                    downloadLifeLinePolicy()
                                }
//                                if (rateScheduleViewModel.totalAssignRoutes == rateScheduleViewModel.downloadCompleteCountPerAssignement) {
//
//                                }
                            }
                        }
                    }

                    EnumClass.RESPONSE_STATUS.ERROR -> {
                        appLoader.dismissLoader()
                        when (it.statusCode) {
                            ConstantData.UNAUTHORIZE_CODE -> {
                                kotlin.run {
                                    resetButtonDownload()
                                    appLoader.dismissLoader()
                                    tokenNotValid()
                                }
                            }
                            ConstantData.NO_CONNECTION_ERROR_CODE -> {
                                kotlin.run {
                                    appLoader.dismissLoader()
                                    helperClass.showDialogMessage(
                                        requireContext(),
                                        "Network problem",
                                        "Please check your internet connection."
                                    )
                                }
                            }
                            ConstantData.INTERNAL_ERROR_CODE -> {
                                kotlin.run {
                                    Snackbar.make(
                                        binding.downloadCard,
                                        it.message,
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }catch (e:java.lang.NullPointerException){
                e.printStackTrace()
            }
        }
    }
    //endregion

    //region DOWNLOAD/OBSERVE ROUTES
    private fun downloadRoutes() {
        if (NetworkChecker().isConnectedToNetwork(requireContext())) {
            Handler(Looper.getMainLooper()).postDelayed({
                userViewModel.userData?.let {
                    lifecycleScope.launch(Dispatchers.IO) {
                        val assignment = routesViewModel.getRouteAssignment()
                        val reader = userViewModel.getReader()
                        if(assignment.isNotEmpty()) {
                            routesViewModel.isFirstDownloadAssignment = false
                        }
                        reader?.let { r ->
                            Handler(Looper.getMainLooper()).post {
                                appLoader.showLoader()
                            }

                            routesViewModel.downloadRoutes(it.Token, 1, r.ReaderId, r.DeviceId)
                        } ?: Toast.makeText(
                            requireContext(),
                            "Sorry, no reader id and device id, cannot proceed",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } ?: tokenNotValid()
            }, 1000)
        } else {
            helperClass.showDialogMessage(
                requireContext(),
                "Network Problem",
                "Please check your connection."
            )
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeRoutes() {

        routesViewModel.apiStateProgress.observe(viewLifecycleOwner) {
            try {
                when (it.statusState) {
                    EnumClass.RESPONSE_STATUS.SUCCESS -> {
                        if (it.isFinish && it.action == "fetchRoutes") {
                            appLoader.dismissLoader()
                            routesViewModel.numberOfCompleted += 1
                            routesViewModel.downloadObserver.value = true
                            binding.tvDownloadRouteProgress.text =
                                routesViewModel.assignmentDownloadComplete.toString() + " complete"
                            binding.progressBarDownload.max = routesViewModel.totalAccounts
                            startDownloadAllContent()
                        }
                    }

                    EnumClass.RESPONSE_STATUS.ERROR -> {
                        appLoader.dismissLoader()
                        when (it.statusCode) {
                            ConstantData.UNAUTHORIZE_CODE -> {
                                kotlin.run {
                                    resetButtonDownload()
                                    appLoader.dismissLoader()
                                    tokenNotValid()
                                }
                            }
                            ConstantData.NO_CONNECTION_ERROR_CODE -> {
                                kotlin.run {
                                    appLoader.dismissLoader()
                                    helperClass.showDialogMessage(
                                        requireContext(),
                                        "Network problem",
                                        "Please check your internet connection."
                                    )
                                }
                            }
                            ConstantData.INTERNAL_ERROR_CODE -> {
                                kotlin.run {
                                    Snackbar.make(
                                        binding.downloadCard,
                                        it.message,
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                    else -> {}
                }
            } catch (e: java.lang.NullPointerException) {
                e.printStackTrace()
            }
        }
    }

    //endregion

    //region clickDownloadButton
    private fun resetDownload() {
        binding.btnReset.isEnabled = false
        binding.btnReset.setOnClickListener {
            try {
                Handler(Looper.getMainLooper()).post {
                    appLoader.showLoader()
                }
                routesViewModel.isFirstDownloadAssignment = true
                accountsViewModel.routesAssignment = 0
                accountsViewModel.accountPerRouteDownload = 0
                rateScheduleViewModel.downloadCompleteCountPerAssignement = 0
                rateScheduleViewModel.totalAssignRoutes = 0
                arrearsViewModel.arrearsPerAccountDownloaded = 0
                averagingViewModel.averagingPerAccountDownloaded = 0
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

                DownloadHelperClass.resetViewText(binding)
                Handler(Looper.getMainLooper()).postDelayed({
                    appLoader.dismissLoader()
                    binding.downloadCard.apply {
                        alpha = 1F
                        isEnabled = true
                    }

                    it.isEnabled = false
                }, 4000)
            } catch (e: java.lang.NullPointerException) {
                e.printStackTrace()
            }
        }
    }

    private fun clickDownloadButton() {
        binding.downloadCard.setOnClickListener {
            it.apply {
                alpha = 0.5F
                isEnabled = false
            }

            Handler(Looper.getMainLooper()).postDelayed({
                binding.btnReset.isEnabled = true
            }, 5000)

            routesViewModel.downloadStarted = true

            downloadRoutes()
        }
    }
    //endregion

    private fun fireAllObserver() {
        observeDownloadComplete()
        observeRateSchedule()
        observeRoutes()
        observeRateSegment()
        observeOMRType()
        observeTowns()
        observeLifeLinePolicy()
        observeSeniorPolicy()
        observedAccounts()
        observeRemarks()
        observeAveraging()
        observeThreshold()
        observe2306And7()
        //observeArrears()
    }

    //region DOWNLOAD/OBSERVE AVERAGING
    private fun downloadAveraging() {
        userViewModel.userData?.let {
            for (account in accountsViewModel.accounts) {
                averagingViewModel.fetchAveraging(
                    token = it.Token,
                    reference = account.AccountID!!,
                    pageNo = 1
                )
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeAveraging() {
        averagingViewModel.apiStateProgress.observe(viewLifecycleOwner) {
            try {
                when (it.statusState) {
                    EnumClass.RESPONSE_STATUS.SUCCESS -> {
                        if (it.action == "fetchAveraging") {
                            binding.tvDownloadAveragingProgress.text =
                                averagingViewModel.pageSizeAverageConsumption.toString()

                            if (it.isFinish) {
                                if (accountsViewModel.accounts.size == averagingViewModel.averagingPerAccountDownloaded) {
                                    routesViewModel.numberOfCompleted += 1
                                    routesViewModel.downloadObserver.value = true
                                    binding.tvDownloadAveragingProgress.text =
                                        averagingViewModel.pageSizeAverageConsumption.toString() + " complete"
                                }
                            }
                        }
                    }

                    EnumClass.RESPONSE_STATUS.ERROR -> {
                        appLoader.dismissLoader()
                        when (it.statusCode) {
                            ConstantData.UNAUTHORIZE_CODE -> {
                                kotlin.run {
                                    tokenNotValid()
                                }
                            }
                            ConstantData.NO_CONNECTION_ERROR_CODE -> {
                                kotlin.run {
                                    helperClass.showDialogMessage(
                                        requireContext(),
                                        "Network problem",
                                        "Please check your internet connection."
                                    )
                                }
                            }
                            ConstantData.INTERNAL_ERROR_CODE -> {
                                kotlin.run {
                                    Snackbar.make(
                                        binding.downloadCard,
                                        "Averaging: ${it.message}",
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }catch (e:java.lang.NullPointerException){
                e.printStackTrace()
            }
        }
    }
    //endregion

    //region DOWNLOAD/OBSERVE ARREARS

    private fun downloadArrears() {
        userViewModel.userData?.let {
            for (account in accountsViewModel.accounts) {
                arrearsViewModel.fetchArrears(it.Token, account.AccountID!!, 1)
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeArrears() {
        arrearsViewModel.apiStateProgress.observe(viewLifecycleOwner) {
            try {
                when (it.statusState) {
                    EnumClass.RESPONSE_STATUS.SUCCESS -> {
                        if (it.action == "fetchArrears") {
                            binding.tvDownloadArrearsProgress.text =
                                arrearsViewModel.pageSizeArrears.toString()
                            if (it.isFinish) {
                                if (accountsViewModel.accounts.size == arrearsViewModel.arrearsPerAccountDownloaded) {
                                    routesViewModel.numberOfCompleted += 1
                                    routesViewModel.downloadObserver.value = true
                                    binding.tvDownloadArrearsProgress.text =
                                        arrearsViewModel.pageSizeArrears.toString() + " complete"
                                }
                            }
                        }
                    }

                    EnumClass.RESPONSE_STATUS.ERROR -> {
                        appLoader.dismissLoader()
                        when (it.statusCode) {
                            ConstantData.UNAUTHORIZE_CODE -> {
                                kotlin.run {
                                    tokenNotValid()
                                }
                            }
                            ConstantData.NO_CONNECTION_ERROR_CODE -> {
                                kotlin.run {
                                    helperClass.showDialogMessage(
                                        requireContext(),
                                        "Network problem",
                                        "Please check your internet connection."
                                    )
                                }
                            }
                            ConstantData.INTERNAL_ERROR_CODE -> {
                                kotlin.run {
                                    Snackbar.make(
                                        binding.downloadCard,
                                        "Arrears: ${it.message}",
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }catch (e:java.lang.NullPointerException){
                e.printStackTrace()
            }
        }
    }
    //endregion

    //region DOWNLOAD/OBSERVE THRESHOLD
    private fun downloadThreshold() {
        userViewModel.userData?.let {
            lifecycleScope.launch(Dispatchers.IO) {
                thresholdViewModel.fetchThreshold(it.Token)
            }
        }
    }
    private fun observeThreshold() {
        thresholdViewModel.apiThresholdState.observe(viewLifecycleOwner) {
            when(it) {
                is ApiResponse.Success -> {
                    routesViewModel.numberOfCompleted += 1
                }
                is ApiResponse.Error -> {
                    Snackbar.make(binding.downloadCard,"Something wrong fetching threshold, please clear data and try again",Snackbar.LENGTH_LONG).show()
                }
                else ->{

                }
            }
        }
    }
    //endregion

    //region DOWNLOAD/OBSERVE TAX CODE AND TAX COMPONENT 2306 and 2307
    private fun download2306And7() {
        lifecycleScope.launch(Dispatchers.IO) {
            userViewModel.userData?.let {
                tax2306And7ViewModel.fetchTaxCode(it.Token)
                tax2306And7ViewModel.fetchTaxComponent(it.Token)
            }
        }
    }

    private fun observe2306And7() {
        tax2306And7ViewModel.taxCodeApiState.observe(viewLifecycleOwner){
            when(it) {
                is ApiResponse.Success -> {
                    routesViewModel.numberOfCompleted += 1
                }
                is ApiResponse.Error -> {
                    Snackbar.make(binding.downloadCard,"Something wrong fetching 2306 bases, please clear data and try again",Snackbar.LENGTH_LONG).show()
                }

                else -> {

                }
            }
        }

        tax2306And7ViewModel.taxComponentApiState.observe(viewLifecycleOwner){
            when(it) {
                is ApiResponse.Success -> {
                    routesViewModel.numberOfCompleted += 1
                }
                is ApiResponse.Error -> {
                    Snackbar.make(binding.downloadCard,"Something wrong fetching 2306 bases, please clear data and try again",Snackbar.LENGTH_LONG).show()
                }

                else -> {

                }
            }
        }
    }
    //endregion


    /**
     * NOTES: download all rates schedule as default
     *  for senior policy and life line policy(fetch using Account Classification): group account classification from rate_schedule table
     *  and others: will base on getRoutes()
     *
     * */
    private fun startDownloadAllContent() {
        appLoader.dismissLoader()
        lifecycleScope.launch(Dispatchers.IO) {
            delay(500)
            routesViewModel.routesByAccountClassification = routesViewModel.getRoutes()
            if(routesViewModel.routesByAccountClassification.isNotEmpty()){
                if(routesViewModel.isFirstDownloadAssignment){
                    omrTypeViewModel.omrRequestType = omrTypeViewModel.getOmrType()
                    downloadRemarks()
                    downloadRateSegment()
                    downloadRateSchedule()
                    downloadAccounts()
                    downloadTown()
                    downloadOMRType()
                    downloadThreshold()
                    download2306And7()
                }else{
                    /**
                     * NOTES: since overall download instance is 13
                     *        set numberOfCompleted to 9 bec. only new route,account, and averaging, town
                     * */
                    routesViewModel.numberOfCompleted = 9
                    downloadAccounts()
                    downloadTown()
                }

            }else{
                lifecycleScope.launch(Dispatchers.Main) {
                    Snackbar.make(binding.downloadCard,"No assignment this time.",Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun resetButtonDownload() {
        binding.downloadCard.alpha = 1F
        binding.downloadCard.isEnabled = true
    }

    private fun updateDownloadStatus() {
        userViewModel.userData?.let {
            for (route in routesViewModel.routesByAccountClassification) {
                routesViewModel.updateDownloadStatus(route.ID, it.Token)
            }
        }
    }

    private fun tokenNotValid() {
        unAuthorizeAlertDialog.unAuthorizedAlert(requireContext(),object :
            IAlertDialogCallback {
            override fun onAlertDialogCallback() {
                val intent = Intent(requireContext(), LoginActivity::class.java)
                myPreferences.savePrefBoolean(ConstantData.ISLOGIN, false)
                startActivity(intent)
                requireActivity().finishAffinity()
            }
        })
    }

    private fun observeDownloadComplete() {
        routesViewModel.downloadObserver.observe(viewLifecycleOwner) {
            if (routesViewModel.downloadStarted) {
                if (routesViewModel.numberOfCompleted == routesViewModel.overAllDownloadContent) {
                    myPreferences.savePrefBoolean(ConstantData.COMPLETE_DOWNLOAD, true)
                    Handler(Looper.getMainLooper()).postDelayed({
                        helperClass.showDialogMessage(
                            requireContext(),
                            "Success",
                            "download complete, thanks for waiting."
                        )
                    },500)

                    resetButtonDownload()
                    updateDownloadStatus()
                }
            }
        }
    }
}
