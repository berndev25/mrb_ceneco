package com.gte.meterreadingceneco.main_feature.presentation.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.ActionBar
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import com.google.zxing.Result
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.util.IScanListener
import com.gte.meterreadingceneco.main_feature.domain.util.ISearchListener
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.OmrTypeModel
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.highervoltage.BigLoadAccountsActivity
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.lowervoltage.LowerVoltageAccountsActivity
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.netmetering.NetMeteringActivity
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.regular.RegularAccountsActivity
import com.gte.meterreadingceneco.main_feature.presentation.view.accounts.viewdetail.ViewDetailsActivity
import java.math.RoundingMode
import java.net.NetworkInterface
import java.text.DecimalFormat
import java.util.*


open class HelperClass {
    fun searchBarHelper(searchView: SearchView, listener: ISearchListener) {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener{
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                listener.onSearchListener(newText.toString())
                return true
            }
        })
    }

    fun searchBarTextTheme(searchView: SearchView,hintColor:Int,textColor:Int){
        val txtSearch = (searchView.findViewById(androidx.appcompat.R.id.search_src_text) as EditText)
        txtSearch.setHintTextColor(hintColor)
        txtSearch.setTextColor(textColor)
    }

    fun getIntentString(bundle: Bundle?, key: String): String {
        bundle.let {
            it?.let { b ->
                return b.getString(key).toString()
            }
        }
        return ""
    }

    fun setUpActionBar( actionBar: ActionBar?,title:String) {
        actionBar!!.title = title
        actionBar.elevation = 4.0F
        actionBar.setDisplayHomeAsUpEnabled(true)
    }

    fun isCameraAvailable(context:Context): Boolean {
        val pm = context.packageManager
        return pm.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }

    //region scanMeterBarCode
    fun scanMeterBarCode(context:Context,callback: IScanListener)  {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Toast.makeText(context,"You declined to allow the app to access your camera", Toast.LENGTH_LONG).show()
                callback.onScanListener(false)
            }
        }

        if (isCameraAvailable(context)) {
            val alertDialogBuilder = AlertDialog.Builder(context)
            alertDialogBuilder.setIcon(R.mipmap.ic_launcher)
            alertDialogBuilder.setCancelable(false)
            alertDialogBuilder.setMessage("You're about to update the serial number of this meter. Click the Update button to proceed.")
            alertDialogBuilder.setPositiveButton(
                "UPDATE"
            ) { _, _ ->
                callback.onScanListener(true)
            }
            alertDialogBuilder.setNegativeButton(
                "CANCEL"
            ) { dialog, _ -> dialog.dismiss()
                callback.onScanListener(false)
            }
            val alertDialog = alertDialogBuilder.create()
            alertDialog.show()
        } else {
            Toast.makeText(context,"Rear Facing Camera Unavailable", Toast.LENGTH_LONG).show()
            callback.onScanListener(false)
        }
    }
    //endregion

    fun getSerialNumber(data: Result?):String {
        val result = data?.let {
            if(it.text.trim().isNotEmpty()) {
                it.getText().toString().trim()
            }else{
                "No Captured Serial"
            }
        } ?: kotlin.run {
            "No Captured Serial"
        }
        val toneG = ToneGenerator(
            AudioManager.STREAM_ALARM, 100
        )

        toneG.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200)

        return result
    }

    fun showDialogMessage(context: Context, title:String, message:String){
        MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setMessage(message)
            .show()
    }


    open fun decimalFormat(value:Double):String {
        val dec = DecimalFormat("#,###.00")
        return dec.format(value)
    }

    open fun decimalPlaces(value:Double,toRoundUp:Boolean):Double {
        val df = DecimalFormat("0.00")
        if(toRoundUp) {
            df.roundingMode = RoundingMode.UP
        }
        return df.format(value).toDouble()
    }

    fun adjustLongText(text:String):String {
        val t = text.subSequence(0,20).toString()
        return "$t..."
    }

    fun getAccountClassAbbreviation(accountClass:String):String {
        when(accountClass.trim().uppercase()) {
            "RESIDENTIAL" -> {
                return EnumClass.ACCOUNTCLASSIFICATION_ABRV.R.toString()
            }

            "LOWER VOLTAGE" -> {
                return EnumClass.ACCOUNTCLASSIFICATION_ABRV.LV.toString()
            }

            "HIGHER VOLTAGE" -> {
                return EnumClass.ACCOUNTCLASSIFICATION_ABRV.HV.toString()
            }
        }

        return ""
    }

    fun getBillMonth(billMonth:String):String{
        val month = billMonth.substring(4)
        val year = billMonth.substring(0,4)
        var mos = ""
        when(month) {
            "01" -> {mos = "Jan"}
            "02" -> {mos = "Feb"}
            "03" -> {mos = "March"}
            "04" -> {mos = "April"}
            "05" -> {mos = "May"}
            "06" -> {mos = "June"}
            "07" -> {mos = "Jul"}
            "08" -> {mos = "Aug"}
            "09" -> {mos = "Sept"}
            "10" -> {mos = "Oct"}
            "11" -> {mos = "Nov"}
            "12" -> {mos = "Dec"}
        }

        return "$mos $year"
    }

    //region intentActivity
    open fun startNewActivity(context: Activity, ac: Account, fromHome: Boolean) {
        val account = Gson().toJson(ac)
        when (ac.AccountClassification.toString().trim().uppercase()) {
            ConstantData.RESEDENTIAL -> {
                val intent: Intent = if (ac.ReadingStatus == EnumClass.AccountEnumStatus.UNREAD.toString()) {
                    if (ac.IsNetMetering) {
                        Intent(context, NetMeteringActivity::class.java)
                    } else {
                        Intent(context, RegularAccountsActivity::class.java)
                    }
                } else {
                    Intent(context, ViewDetailsActivity::class.java)
                }

                intent.putExtra("account", account)
                context.startActivity(intent)
                if (!fromHome) {
                    context.finish()
                }
            }

            ConstantData.LOWER_VOLTAGE -> {
                val intent: Intent = if (ac.ReadingStatus == EnumClass.AccountEnumStatus.UNREAD.toString()) {
                    if (ac.IsNetMetering) {
                        Intent(context, NetMeteringActivity::class.java)
                    } else {
                        Intent(context, LowerVoltageAccountsActivity::class.java)
                    }
                } else {
                    Intent(context, ViewDetailsActivity::class.java)
                }

                intent.putExtra("account", account)
                context.startActivity(intent)
                if (!fromHome) {
                    context.finish()
                }
            }

            ConstantData.HIGHER_VOLTAGE -> {
                val intent: Intent = if (ac.ReadingStatus == EnumClass.AccountEnumStatus.UNREAD.toString()) {
                    Intent(context, BigLoadAccountsActivity::class.java)
                } else {
                    Intent(context, ViewDetailsActivity::class.java)
                }

                intent.putExtra("account", account)
                context.startActivity(intent)
                if (!fromHome) {
                    context.finish()
                }
            }
        }
    }
    //endregion

    //region showDialog
    open fun showDialog(title:String,message:String,context:Context){
        val dialog = MaterialAlertDialogBuilder(context)
        dialog.setTitle(title)
        dialog.setMessage(message)
        dialog.setCancelable(false)
        dialog.setPositiveButton("OK") { d, _ ->
            d.dismiss()
        }
        dialog.show()
    }
    //endregion

    //region app permission
    fun appPermission(context: Activity,appPermissionRequestCode:Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val isCameraGrantedPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
            val requestFineLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val requestCoarseLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val isReadPhoneGrantedPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
            val hasPermissionWrite = ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
            val readExternalPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED

            val minSdk29 = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
            val writePermissionGranted = hasPermissionWrite || minSdk29

            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val hasBluetoothConnectPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
                val hasBluetoothScanPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
                val hasBluetoothPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH) == PackageManager.PERMISSION_GRANTED

                if (!hasPermissionWrite
                    || !isCameraGrantedPermission
                    || !isReadPhoneGrantedPermission
                    || !readExternalPermission
                    || !requestFineLocation
                    || !requestCoarseLocation
                    || !hasBluetoothConnectPermission
                    || !hasBluetoothScanPermission
                    || !hasBluetoothPermission) {
                    ActivityCompat.requestPermissions(
                        context, arrayOf(
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                            Manifest.permission.CAMERA,
                            Manifest.permission.READ_PHONE_STATE,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.BLUETOOTH_CONNECT,
                            Manifest.permission.BLUETOOTH_SCAN,
                            Manifest.permission.BLUETOOTH
                        ),
                        appPermissionRequestCode
                    )
                }
            }else{
                if (!writePermissionGranted
                    || !isCameraGrantedPermission
                    || !isReadPhoneGrantedPermission
                    || !readExternalPermission
                    || !requestFineLocation
                    || !requestCoarseLocation) {
                    ActivityCompat.requestPermissions(
                        context, arrayOf(
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                            Manifest.permission.CAMERA,
                            Manifest.permission.READ_PHONE_STATE,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ),
                        appPermissionRequestCode
                    )
                }
            }
        }
    }
    //endregion

    //region omrRequestType
    fun omrRequestType(ac: Account,omrRequestTypeList: List<OmrTypeModel>): String {
        var omrRequestType = "RegM"
        if (ac.IsChangeMeter) {
            val omrType = omrRequestTypeList.firstOrNull {
                it.TypeCode == "CM"
            }

            omrType?.let {
                omrRequestType = it.TypeCode
            }
        } else if (ac.MeterType == "M") {
            val omrType = omrRequestTypeList.firstOrNull {
                it.TypeCode == "MM"
            }

            omrType?.let {
                omrRequestType = it.TypeCode
            }
        } else if (ac.MeterType == "S") {
            val omrType = omrRequestTypeList.firstOrNull {
                it.TypeCode == "SubM"
            }

            omrType?.let {
                omrRequestType = it.TypeCode
            }
        } else if (ac.IsNetMetering) {
            val omrType = omrRequestTypeList.firstOrNull {
                it.TypeCode == "NetM"
            }

            omrType?.let {
                omrRequestType = it.TypeCode
            }
        } else {
            val omrType = omrRequestTypeList.firstOrNull {
                it.TypeCode == "RegM"
            }

            omrType?.let {
                omrRequestType = it.TypeCode
            }
        }

        return omrRequestType
    }
    //endregion

    //region GET MAC ADDRESS
    @SuppressLint("HardwareIds", "MissingPermission")
    fun getMacAddress(context:Context): String? {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // get android id
            return Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            )
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                try {
                    val all: List<NetworkInterface> =
                        Collections.list(NetworkInterface.getNetworkInterfaces())
                    for (nif in all) {
                        if (!nif.name.equals("wlan0", ignoreCase = true)) continue
                        val macBytes = nif.hardwareAddress ?: return ""
                        val res1 = StringBuilder()
                        for (b in macBytes) {
                            res1.append(String.format("%02X:", b))
                        }
                        if (res1.length > 0) {
                            res1.deleteCharAt(res1.length - 1)
                        }
                        return res1.toString().lowercase(Locale.getDefault())
                        //return "00:54:06:b7:28:2c";
                    }
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            } else {
                @SuppressLint("WifiManagerPotentialLeak") val wimanager = context.getSystemService(
                    Context.WIFI_SERVICE
                ) as WifiManager
                @Suppress("DEPRECATION")
                return wimanager.connectionInfo.macAddress
            }
        }


        return ""
    }
    //endregion

    //region CHECK GPS ENABLED
//    fun isLocationEnabled(context: Context):Boolean {
//        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
//        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(
//            LocationManager.NETWORK_PROVIDER)
//    }
    //endregion

    //region COMPUTE KWH USED
//    fun getKwh(account: Account, forExport: Boolean): Double {
//
//        val kwhUsed: Double = if (forExport) {
//            account.ExportConsumption * account.Multiplier
//        } else {
//            account.Consumption * account.Multiplier + account.Coreloss
//        }
//
//        return FourDecimalPlaces().decimalPlaces(kwhUsed, false)
//    }
    //endregion

    //region GET RATE COMPONENT AMOUNT
//    fun getCharges(
//        rate: RateSchedules,
//        account: Account,
//        forExport: Boolean
//    ): Double {
//        var charge = 0.0
//        when (rate.RateSchedType) {
//            ConstantData.PERKMO,
//            ConstantData.PERMO -> {
//                charge = rate.Amount
//            }
//            ConstantData.PERKWH -> {
//                val kwh: Double = if (rate.RateComponentDetails.trim().uppercase().contains(
//                        ConstantData.CONTAIN_PREVIOUS_MONTH_COMPONENT
//                    )
//                ) {
//                    account.PrevMonthKwh
//                } else {
//                    getKwh(account, forExport)
//                }
//
//                charge = rate.Amount * kwh
//            }
//
//            ConstantData.PERKWHDASHPrevMo,
//            ConstantData.PERKWHPrevMo -> {
//                charge = account.PrevMonthKwh * rate.Amount
//            }
//
//            ConstantData.PERKW -> {
//                charge = account.DemandKW * rate.Amount
//            }
//        }
//
//        return FourDecimalPlaces().decimalPlaces(charge, false)
//    }
    //endregion
}

class DecimalFormatToFour : HelperClass() {
    override fun decimalFormat(value: Double): String {
        val dec = DecimalFormat("#,###.0000")
        return dec.format(value)
    }
}

class DecimalFormatTwo : HelperClass(){
    override fun decimalFormat(value: Double): String {
        val dec = DecimalFormat("0.00")
        return dec.format(value)
    }
}
class FourDecimalPlaces : HelperClass(){
    override fun decimalPlaces(value: Double,toRoundUp:Boolean): Double {
        val df = DecimalFormat("0.0000")
        if(toRoundUp) {
            df.roundingMode = RoundingMode.UP
        }
        return df.format(value).toDouble()
    }
}

class StartActivityFromViewDetails: HelperClass(){
    override fun startNewActivity(context: Activity, ac: Account, fromHome: Boolean) {
        val account = Gson().toJson(ac)
        when(ac.AccountClassification.toString().trim().uppercase()) {
            ConstantData.RESEDENTIAL -> {
                if(ac.IsNetMetering) {
                    val intent = Intent(context, NetMeteringActivity::class.java)
                    intent.putExtra("account",account)
                    context.startActivity(intent)
                    context.finish()
                }else{
                    val intent = Intent(context, RegularAccountsActivity::class.java)
                    intent.putExtra("account",account)
                    context.startActivity(intent)
                    context.finish()
                }
            }

            ConstantData.LOWER_VOLTAGE -> {
                val intent: Intent = if(ac.IsNetMetering) {
                    Intent(context, NetMeteringActivity::class.java)
                }else{
                    Intent(context, LowerVoltageAccountsActivity::class.java)
                }
                intent.putExtra("account",account)
                context.startActivity(intent)
                context.finish()
            }

            ConstantData.HIGHER_VOLTAGE -> {
              val intent = Intent(context, BigLoadAccountsActivity::class.java)
                intent.putExtra("account",account)
                context.startActivity(intent)
                context.finish()
            }
        }
    }
}

class LocationAlertMessage:HelperClass(){
    override fun showDialog(title: String, message: String, context: Context) {
        val dialog = MaterialAlertDialogBuilder(context)
        dialog.setTitle(title)
        dialog.setMessage(message)
        dialog.setCancelable(false)
        dialog.setPositiveButton("Settings") { d, _ ->
            d.dismiss()
            val myIntent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
            context.startActivity(myIntent)
        }
        dialog.show()
    }
}
