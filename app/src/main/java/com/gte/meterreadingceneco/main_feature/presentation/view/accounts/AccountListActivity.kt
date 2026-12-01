package com.gte.meterreadingceneco.main_feature.presentation.view.accounts

import android.annotation.SuppressLint
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import android.window.OnBackInvokedDispatcher
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.core.os.BuildCompat
import androidx.lifecycle.lifecycleScope
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.ActivityAccountListBinding
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.location.domain.usecase.LocationUseCase
import com.gte.meterreadingceneco.core.util.MyAppLoader
import com.gte.meterreadingceneco.main_feature.domain.util.CrypDataImpl
import com.gte.meterreadingceneco.main_feature.domain.util.IAccountsListener
import com.gte.meterreadingceneco.main_feature.domain.util.ISearchListener
import com.gte.meterreadingceneco.main_feature.presentation.adapters.AccountListAdapter
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.util.HelperClass
import com.gte.meterreadingceneco.main_feature.presentation.util.LocationAlertMessage
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.AccountsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@Suppress("DEPRECATION")
@AndroidEntryPoint
class AccountListActivity : AppCompatActivity(), IAccountsListener {
    @Inject
    lateinit var locationService: LocationUseCase
    @Inject
    lateinit var crypData: CrypDataImpl
    private lateinit var binding: ActivityAccountListBinding
    private val accountViewModel: AccountsViewModel by viewModels()
    private var accountList: List<Account> = emptyList()
    private lateinit var appLoader: MyAppLoader
    private var accStatus = ""
    private var routeId = ""
    private val helperClass = HelperClass()

    @SuppressLint("NewApi", "SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overridePendingTransition(R.anim.slide_left_in, R.anim.slide_left_out)
        binding = ActivityAccountListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        helperClass.setUpActionBar(supportActionBar, "Account")

        accStatus = helperClass.getIntentString(intent.extras, "status")
        routeId = helperClass.getIntentString(intent.extras, "routeNo")
        binding.tvRouteNo.text = "Route No: $routeId"
        appLoader = MyAppLoader(this, resources)

        when (accStatus) {
            EnumClass.AccountEnumStatus.UNREAD.toString() -> {
                appLoader.apply {
                    showLoader()
                }

                accountViewModel.getUnreadAccountList(routeId)
                    .observe(this@AccountListActivity) {
                        val list = it.map { a ->
                            crypData.decrypt(a)
                            a.toAccount()
                        }

                        binding.tvNumberRecord.text = "${list.size} records"
                        lifecycleScope.launch(Dispatchers.Main) {
                            populateDateToAdapter(list)
                            appLoader.apply {
                                dismissLoader()
                            }
                        }
                    }
            }
            EnumClass.AccountEnumStatus.UPLOADED.toString() -> {
                appLoader.apply {
                    showLoader()
                }
                accountViewModel.getUploadedAccountList(routeId)
                    .observe(this@AccountListActivity) {
                        val list = it.map { a ->
                            crypData.decrypt(a)
                            a.toAccount()
                        }
                        binding.tvNumberRecord.text = "${list.size} records"
                        lifecycleScope.launch(Dispatchers.Main) {
                            populateDateToAdapter(list)
                            appLoader.apply {
                                dismissLoader()
                            }
                        }
                    }
            }
            EnumClass.AccountEnumStatus.NOTFOUND.toString() -> {
                appLoader.apply {
                    showLoader()
                }
                accountViewModel.getAccountListOfVerificationAndNotFound(
                    EnumClass.AccountEnumStatus.NOTFOUND.toString().trim().lowercase(),
                    EnumClass.AccountEnumStatus.FORVERIFICATION.toString().trim().lowercase(),
                    routeId
                )
                    .observe(this@AccountListActivity) {
                        val list = it.map { a ->
                            crypData.decrypt(a)
                            a.toAccount()
                        }
                        binding.tvNumberRecord.text = "${list.size} records"
                        lifecycleScope.launch(Dispatchers.Main) {
                            populateDateToAdapter(list)
                            appLoader.apply {
                                dismissLoader()
                            }
                        }
                    }
            }
            else -> {
                appLoader.apply {
                    showLoader()
                }
                accountViewModel.getAccountList(accStatus.trim().lowercase(), routeId)
                    .observe(this@AccountListActivity) {
                        val list = it.map { a ->
                            crypData.decrypt(a)
                            a.toAccount()
                        }
                        binding.tvNumberRecord.text = "${list.size} records"
                        lifecycleScope.launch(Dispatchers.Main) {
                            populateDateToAdapter(list)
                            appLoader.apply {
                                dismissLoader()
                            }
                        }
                    }
            }
        }

        prepareSearchBar()
        observeSearch()
        backPress()
    }

    private fun populateDateToAdapter(list: List<Account>) {
        if (list.isEmpty()) {
            binding.contentLinear.visibility = View.GONE
            binding.tvNoRecord.visibility = View.VISIBLE
        } else {
            binding.contentLinear.visibility = View.VISIBLE
            binding.tvNoRecord.visibility = View.GONE
            accountList = list
            prepareAdapter(list)
        }
    }

    override fun onResume() {
        super.onResume()
        if (!locationService.isLocationEnabled(this)) {
            val locationDialog = LocationAlertMessage()
            locationDialog.showDialog(
                title = "Enable location",
                message = "Please need to enable location to capture coordinates.",
                context = this
            )
        }
    }

    override fun onPause() {
        appLoader.apply {
            if(!isDestroyed) {
                dismissLoader()
            }
        }
        super.onPause()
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

    private fun prepareAdapter(accounts: List<Account>) {
        val adapter = AccountListAdapter(this)
        binding.rcyAccList.setHasFixedSize(true)
        binding.rcyAccList.adapter = adapter
        adapter.setAdapter(accounts, this)
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun prepareSearchBar() {
        val textColor = resources.getColor(R.color.seed, null)
        val hintColor = resources.getColor(R.color.md_theme_light_outline, null)
        val searchView: androidx.appcompat.widget.SearchView = findViewById(R.id.search_bar)
        searchView.queryHint = "Search account"
        helperClass.searchBarTextTheme(binding.searchBar, hintColor, textColor)
        helperClass.searchBarHelper(binding.searchBar, object : ISearchListener {
            override fun onSearchListener(searchText: String) {
                if (searchText.isNotEmpty()) {
                    accountViewModel.searchAccount(routeId, searchText, accStatus)
                } else {
                    prepareAdapter(accountList)
                }
            }
        })
    }

    private fun observeSearch(){
        accountViewModel.accountState.observe(this) {
            if(it.responseCode == "000") {
                @Suppress("UNCHECKED_CAST")
                prepareAdapter(it.data as List<Account>)
            }
        }
    }

    override fun onSelectedAccounts(account: Account?) {
        try {
            if (account == null) {
                Toast.makeText(this, "Not found in the record.", Toast.LENGTH_LONG).show()
            } else {
                if (accStatus != EnumClass.AccountEnumStatus.UPLOADED.toString()) {
                    helperClass.startNewActivity(this, account, true)
                }
            }
        } catch (e: NullPointerException) {
            Toast.makeText(this, e.message.toString(), Toast.LENGTH_LONG).show()
        }
    }
}