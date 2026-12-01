package com.gte.meterreadingceneco.main_feature.presentation.view.accounts

import android.annotation.SuppressLint
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import android.window.OnBackInvokedDispatcher
import androidx.activity.OnBackPressedCallback
import androidx.core.os.BuildCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.ActivityGoogleMapBinding
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.presentation.util.HelperClass


@Suppress("DEPRECATION")
class GoogleMapActivity : AppCompatActivity() {
    private lateinit var binding:ActivityGoogleMapBinding

    private var mLongitude = 0.00
    private var mLatitude = 0.00
    private var clientName = ""
    private var clientAddress = ""
    private val helper = HelperClass()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGoogleMapBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        helper.setUpActionBar(supportActionBar,"Current Location")

        try {
            mLatitude = helper.getIntentString(intent.extras, ConstantData.LATITUDE).toDouble()
            mLongitude = helper.getIntentString(intent.extras, ConstantData.LONGITUDE).toDouble()
            clientName = helper.getIntentString(intent.extras, ConstantData.CLIENT_NAME)
            clientAddress = helper.getIntentString(intent.extras, ConstantData.CLIENT_ADDRESS)

            val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment?
            mapFragment?.getMapAsync(callback)
        }catch (e:NumberFormatException) {
            Toast.makeText(this,"Coordinates is not valid",Toast.LENGTH_LONG).show()
        }

        backPress()
    }

    private val callback = OnMapReadyCallback { googleMap: GoogleMap? ->
        if (googleMap != null) {
            googleMap.mapType = GoogleMap.MAP_TYPE_HYBRID
            this.showLocation(
                googleMap
            )
        }
    }

    private fun showLocation(googleMap: GoogleMap) {
        val location = LatLng(mLatitude, mLongitude)
        googleMap.addMarker(
            MarkerOptions().position(location).snippet(clientAddress).title(clientName)
        )
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 20f))
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    @SuppressLint("NewApi")
    @androidx.annotation.OptIn(BuildCompat.PrereleaseSdkCheck::class)
    private fun backPress(){
        if (BuildCompat.isAtLeastT()) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT
            ) {
                finish()
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_right_out);
            }
        } else {
            onBackPressedDispatcher.addCallback(this /* lifecycle owner */, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    finish()
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_right_out);
                }
            })
        }
    }
}