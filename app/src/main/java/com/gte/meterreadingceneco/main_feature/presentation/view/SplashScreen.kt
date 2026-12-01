package com.gte.meterreadingceneco.main_feature.presentation.view

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.gte.meterreadingceneco.MainActivity
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.ActivitySplashScreenBinding
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.MyPreferences
import com.scottyab.rootbeer.RootBeer

@Suppress("DEPRECATION")
@SuppressLint("CustomSplashScreen")
class SplashScreen : AppCompatActivity() {
    private lateinit var binding: ActivitySplashScreenBinding
    private lateinit var myPreferences: MyPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_left_out)
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        myPreferences = MyPreferences.getInstance(this)
        val rootBeer = RootBeer(this)
        if(rootBeer.isRootedWithBusyBoxCheck){
            val alertDialog = AlertDialog.Builder(this)
            alertDialog.setTitle("Detected Problem")
            alertDialog.setCancelable(false)
            alertDialog
                .setMessage("Sorry, cannot proceed because the device detected harmful.")
            alertDialog.show()
        }else{
            val isLogin = myPreferences.getPrefBoolean(ConstantData.ISLOGIN)
            if(isLogin) {
                Handler(Looper.getMainLooper()).postDelayed({
                    intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                }, (3100).toLong())
            }else {
                Handler(Looper.getMainLooper()).postDelayed({
                    intent = Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                }, (3100).toLong())
            }
        }

        //TEST
//        val isLogin = myPreferences.getPrefBoolean(ConstantData.ISLOGIN)
//        if(isLogin) {
//            Handler(Looper.getMainLooper()).postDelayed({
//                intent = Intent(this, MainActivity::class.java)
//                startActivity(intent)
//                finish()
//            }, (3100).toLong())
//        }else {
//            Handler(Looper.getMainLooper()).postDelayed({
//                intent = Intent(this, LoginActivity::class.java)
//                startActivity(intent)
//                finish()
//            }, (3100).toLong())
//        }
    }
}