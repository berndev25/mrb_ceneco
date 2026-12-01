package com.gte.meterreadingceneco.main_feature.presentation.view

import android.annotation.SuppressLint
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.gte.meterreadingceneco.MainActivity
import com.gte.meterreadingceneco.core.SystemUtil
import com.gte.meterreadingceneco.core.util.*
import com.gte.meterreadingceneco.databinding.ActivityLogin2Binding
import com.gte.meterreadingceneco.main_feature.presentation.util.HelperClass
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.user.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    private lateinit var appLoader: MyAppLoader
    @Inject
    lateinit var preferences: MyPreferences

    private lateinit var binding:ActivityLogin2Binding
    private val userViewModel: UserViewModel by viewModels()
    private val helperClass = HelperClass()

    @Inject
    lateinit var systemUtil: SystemUtil
    private var deviceId:String = ""
    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogin2Binding.inflate(layoutInflater)
        setContentView(binding.root)
        appLoader = MyAppLoader(this,resources)
        deviceId = systemUtil.getDeviceId(contentResolver,preferences)
        binding.tvDeviceId.text = "DEVICE ID: $deviceId"

//        deviceId = "69A0F5BB708367B4"
//        binding.txtUserName.editText!!.setText("BERNZMRB")
//        binding.txtPassword.editText!!.setText("password")

        binding.btnLogin.setOnClickListener {
            val username = binding.txtUserName.editText!!.text.toString()
            val password = binding.txtPassword.editText!!.text.toString()
            if(password.isEmpty() || password.isBlank()) {
                binding.txtPassword.error = "Required password"
                return@setOnClickListener
            }

            if(username.isEmpty() || username.isBlank()) {
                binding.txtUserName.error = "Required username"
                return@setOnClickListener
            }

            val networkStatus = NetworkChecker().isConnectedToNetwork(this)
            if(networkStatus) {
                lifecycleScope.launch(Dispatchers.IO) {
                    appLoader.showLoader()
                    lifecycleScope.launch(Dispatchers.IO) {
                        Handler(Looper.getMainLooper()).postDelayed({
                            userViewModel.userLogin(username, password)
                        },1000)
                    }
                }
            }else{
                helperClass.showDialogMessage(this,"Connection","No internet connection. please check.")
            }
        }



        observeApiState()
    }
    private fun observeApiState(){
        userViewModel.apiStateProgress.observe(this){
            when(it.statusState) {
                EnumClass.RESPONSE_STATUS.SUCCESS -> {
                    if(it.isFinish && it.action == "login") {
                        lifecycleScope.launch(Dispatchers.IO){
                            val userData = userViewModel.getUser()
                            Handler(Looper.getMainLooper()).postDelayed({
                                userViewModel.fetchReaderDevice(userData)
                            },1000)
                        }
                    }
                }

                EnumClass.RESPONSE_STATUS.ERROR -> {
                    when(it.statusCode){
                        ConstantData.UNAUTHORIZE_CODE -> {

                        }
                        ConstantData.NO_CONNECTION_ERROR_CODE -> {
                            kotlin.run {
                                appLoader.dismissLoader()
                                helperClass.showDialogMessage(this,"Network problem","Please check your internet connection.")
                            }
                        }
                        ConstantData.INTERNAL_ERROR_CODE -> {
                            kotlin.run {
                                appLoader.dismissLoader()
                                Snackbar.make(binding.btnLogin,it.message, Snackbar.LENGTH_LONG).show()
                            }
                        }
                    }
                }
                else -> {}
            }
        }

        userViewModel.apiStateProgressReader.observe(this){
            when(it.statusState) {
                EnumClass.RESPONSE_STATUS.SUCCESS -> {
                   if(it.isFinish && it.action == "fetchReader"){
                       lifecycleScope.launch(Dispatchers.IO) {
                           val readerDevice = userViewModel.getReader()
                           val userData = userViewModel.getUser()
                           readerDevice?.let { r ->
                               //if("69A0F5BB708367B4".lowercase() == deviceId.trim().lowercase())
                               if(r.DeviceId.trim().lowercase() == deviceId.trim().lowercase())
                               {
                                   lifecycleScope.launch(Dispatchers.Main) {
                                       appLoader.dismissLoader()
                                       preferences.savePrefBoolean(ConstantData.ISLOGIN,true)
                                       startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                                       finish()
                                   }
                               }else{
                                   userData?.let { u ->
                                       userViewModel.logoutUser(u.Token)
                                   }

                                   appLoader.dismissLoader()
                                   Snackbar.make(binding.btnLogin,"Sorry your device is not registered.",Snackbar.LENGTH_LONG).show()
                               }
                           } ?: kotlin.run {
                               userData?.let { u ->
                                   userViewModel.logoutUser(u.Token)
                               }
                               appLoader.dismissLoader()
                               Snackbar.make(binding.btnLogin,"Sorry your device is not registered.",Snackbar.LENGTH_LONG).show()
                           }
                       }
                    }
                }

                EnumClass.RESPONSE_STATUS.ERROR -> {
                    lifecycleScope.launch(Dispatchers.IO) {
                        userViewModel.getUser()?.let {
                                u ->
                            userViewModel.logoutUser(u.Token)
                        }
                    }

                    when(it.statusCode){
                        ConstantData.UNAUTHORIZE_CODE -> {

                        }
                        ConstantData.NO_CONNECTION_ERROR_CODE -> {
                            kotlin.run {
                                appLoader.dismissLoader()
                                helperClass.showDialogMessage(this,"Network problem","Please check your internet connection.")
                            }
                        }
                        ConstantData.INTERNAL_ERROR_CODE -> {
                            kotlin.run {
                                appLoader.dismissLoader()
                                Snackbar.make(binding.btnLogin,it.message, Snackbar.LENGTH_LONG).show()
                            }
                        }
                        else -> {
                            kotlin.run {
                                appLoader.dismissLoader()
                                Snackbar.make(binding.btnLogin,it.message, Snackbar.LENGTH_LONG).show()
                            }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}