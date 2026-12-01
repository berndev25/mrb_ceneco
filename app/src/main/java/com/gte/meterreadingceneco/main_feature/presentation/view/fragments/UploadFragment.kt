package com.gte.meterreadingceneco.main_feature.presentation.view.fragments

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.*
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.core.util.DateToday
import com.gte.meterreadingceneco.core.util.MyAppLoader
import com.gte.meterreadingceneco.core.util.MyPreferences
import com.gte.meterreadingceneco.core.util.NetworkChecker
import com.gte.meterreadingceneco.databinding.UploadFragmentBinding
import com.gte.meterreadingceneco.main_feature.domain.util.CrypDataImpl
import com.gte.meterreadingceneco.main_feature.domain.util.IAppResources
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSchedules
import com.gte.meterreadingceneco.main_feature.presentation.view.fragments.dialogs.UploadUIFragment
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.AccountsViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RateScheduleViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.user.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class UploadFragment : Fragment() {
    var activityResultExportDB = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        exportDBResult(result)
    }

    @Inject lateinit var appResource: IAppResources
    @Inject
    lateinit var myPreferences: MyPreferences
    @Inject lateinit var crypData: CrypDataImpl
    private val accountViewModel: AccountsViewModel by activityViewModels()
    private val rateScheduleViewModel: RateScheduleViewModel by activityViewModels()
    private val userViewModel: UserViewModel by activityViewModels()
    private val routeViewModel: RoutesViewModel by activityViewModels()

    private val TAG:String = "UploadFragment"

    private lateinit var binding: UploadFragmentBinding
    private lateinit var appLoader: MyAppLoader
    private var rateScheduleList:List<RateSchedules> = emptyList()

    private var exportTag = "0"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.upload_fragment, container, false)
    }


    @SuppressLint("NewApi")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding = UploadFragmentBinding.bind(view)

        accountViewModel.getAccounts().observe(viewLifecycleOwner){
            val list = it.map { a -> a.toAccount() }

            val unreadCount = list.filter {
                a -> a.ReadingStatus == "UNREAD"
            }

            val readCount = list.filter {
                a -> a.ReadingStatus != "UNREAD" && a.ReadingStatus != "ERROR" && a.UploadStatus == 0
            }

            val uploadedCount = list.filter {
                    a -> a.UploadStatus == 1
            }

            binding.tvReadCount.text = readCount.size.toString()
            binding.tvUnreadCount.text = unreadCount.size.toString()
            binding.tvUploadedCount.text = uploadedCount.size.toString()
        }

        rateScheduleViewModel.getRateScheduleLiveData().observe(viewLifecycleOwner){
            rateScheduleList = it.map {
                r ->
                crypData.decrypt(r)
                r.toRateSchedule()
            }
        }

        appLoader = MyAppLoader(requireContext(),resources)

        binding.btnUpload.setOnClickListener {
            if(!NetworkChecker().isConnectedToNetwork(requireContext())) {
                Toast.makeText(requireContext(),"No internet connection please check",Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            lifecycleScope.launch(Dispatchers.IO){
                val accounts = accountViewModel.accountsToUpload()
                userViewModel.userData = userViewModel.getUser()
                val routeList = routeViewModel.getRouteAssignment()
                if(accounts.isEmpty()) {
                    lifecycleScope.launch(Dispatchers.Main){
                        Snackbar.make(binding.btnResetUpload,"No accounts to be upload",Snackbar.LENGTH_LONG).show()
                    }
                }else{
                    val dialog = UploadUIFragment()
                    dialog.isCancelable = false
                    UploadUIFragment.accounts = accounts
                    UploadUIFragment.userData = userViewModel.userData
                    UploadUIFragment.routeList = routeList
                    UploadUIFragment.rateScheduleList = rateScheduleList
                    dialog.show(parentFragmentManager,"UploadUIFragment")
                }
            }
        }

//        binding.btnResetUpload.setOnClickListener {
//            accountViewModel.resetUpload()
//            Handler(Looper.getMainLooper()).postDelayed({
//               Toast.makeText(requireContext(),"Done resetting upload",Toast.LENGTH_LONG).show()
//            },1000)
//        }
//
        binding.btnExport.setOnClickListener {
            exportTag = "0"
            exportDB()
        }
    }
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
            activityResultExportDB.launch(Intent.createChooser(intent, "Select folder, use sd card"))
        } else {
            //check if sd card is available
            lifecycleScope.launch(Dispatchers.IO){
                val exportDb = appResource.exportDatabaseBelowSDK30()
                if(exportDb) {
                    lifecycleScope.launch(Dispatchers.Main){
                        appLoader.dismissLoader()
                        Toast.makeText(
                            requireContext(),
                            "Export data successfully",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }else{
                    lifecycleScope.launch(Dispatchers.Main){
                        appLoader.dismissLoader()
                        Toast.makeText(
                            requireContext(),
                            "Cannot export data, please try again.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    //MARK -- FROM EXPORT BUTTON
    @SuppressLint("Recycle")
    private fun exportDBResult(result: ActivityResult?) {
        if(Activity.RESULT_OK == result!!.resultCode){
            try {
                val d = result.data!!.data!!
                lifecycleScope.launch(Dispatchers.IO){
                    val exportDb = appResource.exportDatabaseSDK30Up(requireContext(),d)
                    if(exportDb) {
                        lifecycleScope.launch(Dispatchers.Main){
                            appLoader.dismissLoader()
                            Toast.makeText(
                                requireContext(),
                                "Export data successfully",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }else{
                        lifecycleScope.launch(Dispatchers.Main){
                            appLoader.dismissLoader()
                            Toast.makeText(
                                requireContext(),
                                "Cannot export data, please try again.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            } catch (e: NullPointerException) {
                e.printStackTrace()
                Handler(Looper.getMainLooper()).post {
                    appLoader.dismissLoader()
                    Toast.makeText(
                        requireContext(),
                        "Sorry,unable to read output stream back up db uri, please contact your admin.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }else{
            Handler(Looper.getMainLooper()).post {
                appLoader.dismissLoader()
            }
        }
    }
}
