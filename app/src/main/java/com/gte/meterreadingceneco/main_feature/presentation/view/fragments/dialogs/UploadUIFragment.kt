package com.gte.meterreadingceneco.main_feature.presentation.view.fragments.dialogs

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.core.AppAlertDialog
import com.gte.meterreadingceneco.core.UnAuthorizeAlertDialog
import com.gte.meterreadingceneco.core.interfaces.IAlertDialogCallback
import com.gte.meterreadingceneco.core.util.AppNotificationDialog
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.DateToday
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.core.util.MyPreferences
import com.gte.meterreadingceneco.core.util.NetworkChecker
import com.gte.meterreadingceneco.databinding.FragmentUploadUIBinding
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadNotFound
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadReadingModel
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.OmrTypeModel
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSchedules
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import com.gte.meterreadingceneco.main_feature.presentation.data_model.UserModel
import com.gte.meterreadingceneco.main_feature.presentation.util.FourDecimalPlaces
import com.gte.meterreadingceneco.main_feature.presentation.view.LoginActivity
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.AccountsViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.OMRTypeViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.ReadingToUploadVM
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject


private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class UploadUIFragment : DialogFragment() {
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var binding: FragmentUploadUIBinding
    private val routesViewModel: RoutesViewModel by activityViewModels()
    private val accountViewModel: AccountsViewModel by activityViewModels()
    private val omrTypeViewModel: OMRTypeViewModel by activityViewModels()
    private val readingToUploadVM: ReadingToUploadVM by activityViewModels()

    @Inject
    lateinit var unAuthorizeAlertDialog: UnAuthorizeAlertDialog

    @Inject
    lateinit var myPreferences: MyPreferences
    private var finishUpload: Boolean = false
    private val dateClassHelper = DateToday()
    private val helperClass = FourDecimalPlaces()
    private var omrRequestType: List<OmrTypeModel> = emptyList()

    companion object {
        var accounts: List<Account> = emptyList()
        var userData: UserModel? = null
        var rateScheduleList: List<RateSchedules> = emptyList()
        var routeList: List<Routes> = emptyList()

        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            UploadUIFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }

        setStyle(STYLE_NORMAL, android.R.style.Theme_NoTitleBar_Fullscreen)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_upload_u_i, container, false)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentUploadUIBinding.bind(view)
        accountViewModel.uploadCount = 0
        binding.tvUpload.text = "uploading ${accountViewModel.uploadCount} out of ${accounts.size}"

        //Upload fires
        lifecycleScope.launch(Dispatchers.IO) {
            startUploading()
        }

        //region OBSERVE UPLOADING AND IS READ
        observeUploadState()
        observeStateUpdateIsRead()
        //endregion

        binding.closeDialog.setOnClickListener {
            if (finishUpload) {
                dismiss()
            } else {
                val dialog = MaterialAlertDialogBuilder(requireContext())
                dialog.setTitle("Attempt to stop")
                dialog.setMessage("Are you sure do want to stop uploading?")
                dialog.setCancelable(false)
                dialog.setPositiveButton("YES") { d, _ ->
                    accountViewModel.uploadCount = 0
                    binding.tvUpload.text = ""

                    d.dismiss()
                    dismiss()
                }
                dialog.setNegativeButton("No", null)
                dialog.show()
            }
        }
    }

    private fun defineReadingStatus(account: Account): EnumClass.AccountEnumStatus {
        return when (account.ReadingStatus) {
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
    }

    private fun startUploading() {

        if(!NetworkChecker().isConnectedToNetwork(requireContext())) {
            accountViewModel.accountIndex = 0
            Toast.makeText(requireContext(),"No internet connection please check",Toast.LENGTH_LONG).show()
            return
        }

        userData?.let { user ->
            val index = accountViewModel.accountIndex
            if(index < accounts.size) {
                val account = accounts[index]
                val route = routeList.firstOrNull {
                    it.pID == account.RouteRef
                }

                    val readingStatusEnum = defineReadingStatus(account)
                    if (readingStatusEnum != EnumClass.AccountEnumStatus.NOTFOUND) {
                        val accToUpload = prepareAccount(account, route)
                        accToUpload?.let {
                            accountViewModel.upLoadReading(
                                token = user.Token,
                                data = it,
                                readingStatus = readingStatusEnum
                            )
                        } ?: kotlin.run {
                            toastMessage("Please check no reading account to upload.")
                        }
                    } else {
                        val ac = prepareNotFoundAccount(account)
                        ac?.let {
                            userData?.let { user ->
                                accountViewModel.uploadNotFound(
                                    token = user.Token,
                                    data = ac
                                )
                            }
                        } ?: kotlin.run {
                            toastMessage("Please check no reading account to upload.")
                        }
                    }
            }

            if(accounts.isNotEmpty() && index == accounts.size - 1) {
                //region UPDATING STATUS VIA API
                updateIsReadAndIsUploadStatus()
                //endregion
            }

            //region FOR LOOP
//            for (account in accounts) {
//                if (stopMakingRequest) {
//                    break
//                }
//                lifecycleScope.launch(Dispatchers.IO) {
//
//                    val route = routeList.firstOrNull {
//                        it.pID == account.RouteRef
//                    }
//
//                    val readingStatusEnum = defineReadingStatus(account)
//                    if (readingStatusEnum != EnumClass.AccountEnumStatus.NOTFOUND) {
//                        // Log.e("Upload","routeList: $route")
//                        val accToUpload = async {
//                            prepareAccount(account, route)
//                        }
//
//                        val ac = accToUpload.await()
//                        ac?.let {
//                            accountViewModel.upLoadReading(
//                                token = user.Token,
//                                data = it,
//                                readingStatus = readingStatusEnum
//                            )
//                        } ?: kotlin.run {
//                            stopProcess = true
//                            cancel()
//                        }
//                    } else {
//                        val ac = prepareNotFoundAccount(account)
//                        ac?.let {
//                            userData?.let { user ->
//                                accountViewModel.uploadNotFound(
//                                    token = user.Token,
//                                    data = ac
//                                )
//                            } ?: kotlin.run {
//                                cancel()
//                                stopProcess = true
//                            }
//                        } ?: kotlin.run {
//                            cancel()
//                            stopProcess = true
//                        }
//                    }
//                }
//
//                if (stopProcess) {
//                    AppNotificationDialog.showMessageDialog(
//                        requireContext(),
//                        "Process error",
//                        "Sorry cannot continue because something missing to your request, please refresh app."
//                    )
//                    break
//                }
//            }
            //endregion

        } ?: kotlin.run {
            AppNotificationDialog.showMessageDialog(
                requireContext(),
                "Process error",
                "Sorry cannot continue because something missing to your request, please refresh app."
            )
        }
    }

    //region MONITOR UPLOAD STATE
    @SuppressLint("SetTextI18n")
    private fun observeUploadState() {
        accountViewModel.apiUploadState.observe(viewLifecycleOwner) {
            binding.tvUpload.text =
                "uploading ${accountViewModel.uploadCount} out of ${accounts.size}"
            when (it.statusState) {
                EnumClass.RESPONSE_STATUS.SUCCESS -> {
                    Handler(Looper.getMainLooper()).post {
                        if (it.message == "Record already exist."
                            || it.message.lowercase().contains("invalid computed value")
                        ) {
                            Snackbar.make(
                                binding.tvUpload,
                                "Account already billed.",
                                Snackbar.LENGTH_LONG
                            ).show()
                        } else {
                            if (accounts.size == accountViewModel.uploadCount) {
                                finishUpload = true
                                binding.tvUploadComplete.text = ConstantData.UPLOAD_COMPLETE
                                accountViewModel.accountIndex = 0
                            }
                        }
                    }

                    // continue upload
                    accountViewModel.accountIndex += 1
                    startUploading()
                }

                EnumClass.RESPONSE_STATUS.ERROR -> {
                    when (it.statusCode) {
                        ConstantData.UNAUTHORIZE_CODE -> {
                            unAuthorizeAlertDialog.unAuthorizedAlert(requireContext(),object :
                                IAlertDialogCallback {
                                override fun onAlertDialogCallback() {
                                    val intent = Intent(requireContext(), LoginActivity::class.java)
                                    myPreferences.savePrefBoolean(ConstantData.ISLOGIN, false)
                                    startActivity(intent)
                                    requireActivity().finishAffinity()
                                }
                            })
//                            Handler(Looper.getMainLooper()).post {
//                                //stopMakingRequest = true
//                                val dialog = MaterialAlertDialogBuilder(requireContext())
//                                dialog.setTitle("Oops!!!")
//                                dialog.setMessage("Sorry you are unable to upload this time, it requires you to login.")
//                                dialog.setCancelable(false)
//                                dialog.setPositiveButton("LOGIN") { d, _ ->
//                                    d.dismiss()
//                                    val intent = Intent(requireContext(), LoginActivity::class.java)
//                                    myPreferences.savePrefBoolean(ConstantData.ISLOGIN, false)
//                                    startActivity(intent)
//                                    requireActivity().finishAffinity()
//                                }
//                                dialog.setNegativeButton("No", null)
//                                dialog.show()
//                            }
                        }
                        ConstantData.API_EXCEPTION_ERROR_CODE -> {
                            accountViewModel.accountIndex = 0
                            AppNotificationDialog.showMessageDialog(
                                requireContext(),
                                "Response Error",
                                it.message
                            )
                        }
                        else -> {
                            // continue upload
                            accountViewModel.accountIndex += 1
                            startUploading()
                            Snackbar.make(binding.tvUpload, it.message, Snackbar.LENGTH_LONG).show()
                        }
                    }
                }

                else -> {}
            }
        }
    }
    //endregion

    //region UPDATE STATUS ISREAD AND ISUPLOAD
    private fun updateIsReadAndIsUploadStatus() {
        val aList = accounts.distinctBy { d -> d.RouteRef }
        lifecycleScope.launch(Dispatchers.IO) {
            userData?.let { u ->
                for (a in aList) {
                    val route = routeList.firstOrNull { r ->
                        r.pID == a.RouteRef
                    }
                    routesViewModel.updateReadAssignment(
                        routeId = route!!.ID,
                        token = u.Token
                    )
                }
                for (a in aList) {
                    val route = routeList.firstOrNull { r ->
                        r.pID == a.RouteRef
                    }
                    routesViewModel.updateUploadAssignment(
                        routeId = route!!.ID,
                        token = u.Token
                    )
                }
            }
        }
    }
    //endregion

    //region MONITOR UPDATING IS READ STATUS
    private fun observeStateUpdateIsRead() {
        routesViewModel.apiStateAssignmentReadProgress.observe(viewLifecycleOwner) {
            when (it.statusState) {
                EnumClass.RESPONSE_STATUS.SUCCESS -> {
                    Log.e("Upload", "Update is read - Success")
                }

                EnumClass.RESPONSE_STATUS.ERROR -> {
                    Log.e("Upload", "Update is read - Error")
                }

                else -> {}
            }
        }
        routesViewModel.apiStateAssignmentUploadStatusProgress.observe(viewLifecycleOwner) {
            when (it.statusState) {
                EnumClass.RESPONSE_STATUS.SUCCESS -> {
                    Log.e("Upload", "Update isUpload - Success")
                }

                EnumClass.RESPONSE_STATUS.ERROR -> {
                    Log.e("Upload", "Update isUpload - Error")
                }

                else -> {}
            }
        }
    }
    //endregion

    //region TOAST MESSAGE
    private fun toastMessage(message: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
        }
    }
    //endregion

    //region PREPARE ACCOUNT
    private fun prepareAccount(account: Account, route: Routes?): UploadReadingModel? {
        var toUpload: UploadReadingModel? = null
        account.let { ac ->
            if (omrRequestType.isEmpty())
                omrRequestType = omrTypeViewModel.getOmrType()


            val requestType = helperClass.omrRequestType(ac, omrRequestType)
            route?.let { r ->
                val allowAverage =
                    myPreferences.getPrefBoolean(ConstantData.ALLOW_AVERAGING)
                //change this if necessary request type,PrevFinalReading
                val kwhUsed = helperClass.decimalPlaces(
                    ac.Consumption!!.toDouble() * ac.Multiplier + ac.Coreloss,
                    false
                )
                val rateSched = rateScheduleList.firstOrNull { sched ->
                    ac.Extra1!!.trim() == sched.RateCode && ac.AccountClassification!!.lowercase()
                        .trim() == sched.AccountClassification.lowercase().trim()
                }

                rateSched?.let { rs ->
                    val dateRead = dateClassHelper.formatDate(
                        ConstantData.DATE_PATTERN_4,
                        ConstantData.DATE_PATTERN_1,
                        ac.DateRead!!
                    )

                    toUpload = readingToUploadVM.dataToUpload(ac,r,requestType)
                        .copy(DateRead = dateRead, PeriodFrom = rs.DateFrom, PeriodTo = rs.DateTo, TotalKwh = kwhUsed, ForAveraging = allowAverage)
                }
            }
        }
        return toUpload
    }
    //endregion

    //region PREPARE NOT FOUND
    private fun prepareNotFoundAccount(account: Account?): UploadNotFound? {
        val notFoundAccount: UploadNotFound? = null
        account?.let { ac ->
            try {
                val dateRead = dateClassHelper.formatDate(
                    ConstantData.DATE_PATTERN_4,
                    ConstantData.DATE_PATTERN_1,
                    ac.DateRead!!
                )
                return UploadNotFound(
                    ac.pID,
                    ac.ForDownloadReference!!,
                    ac.AccountID!!,
                    ac.ID,
                    ac.MeterSerialNo!!,
                    ac.Remarks!!,
                    dateRead
                )
            } catch (e: NullPointerException) {
                Toast.makeText(
                    requireContext(),
                    "Some require data is null, please check",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        return notFoundAccount
    }
    //endregion
}