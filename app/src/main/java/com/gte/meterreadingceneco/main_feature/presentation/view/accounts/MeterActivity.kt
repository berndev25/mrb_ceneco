package com.gte.meterreadingceneco.main_feature.presentation.view.accounts

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.ActivityMeterBinding

/**MARK -- this activity to determine the meter is for NotFound,Input Reading, Classification, View map*/

@Suppress("DEPRECATION")
class MeterActivity : AppCompatActivity() {

    private lateinit var binding:ActivityMeterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overridePendingTransition(R.anim.slide_left_in, R.anim.slide_left_out)
        binding = ActivityMeterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        val actionBar = supportActionBar
        actionBar!!.title = "Account"
        actionBar.elevation = 4.0F
        actionBar.setDisplayHomeAsUpEnabled(true)

        buttonClick()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_right_out)
        return true
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        @Suppress("DEPRECATION")
        super.onBackPressed()
        finish()
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_right_out);
    }

    private fun buttonClick() {

    }
}