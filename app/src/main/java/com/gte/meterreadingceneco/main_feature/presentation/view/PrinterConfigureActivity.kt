package com.gte.meterreadingceneco.main_feature.presentation.view

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.gte.meterreadingceneco.MainActivity
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.ActivityPrinterConfigureBinding
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.printer.woosim.domain.usecase.MobilePrinter
import com.gte.meterreadingceneco.core.util.MyAppLoader
import com.gte.meterreadingceneco.main_feature.domain.util.IConnectPrinter

class PrinterConfigureActivity : AppCompatActivity(), IConnectPrinter {
    @SuppressLint("StaticFieldLeak")
    private lateinit var binding: ActivityPrinterConfigureBinding
    private var mNewDevicesArrayAdapter: ArrayAdapter<String>? = null
    private var mBtAdapter: BluetoothAdapter? = null
    @SuppressLint("StaticFieldLeak")
    private var mobilePrinter: MobilePrinter? = null
    private val extractdata = ByteArray(300)
    private lateinit var appLoader: MyAppLoader

    // PRINTER TYPE
    private var printerType:String = ""

    //region ON CREATE
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrinterConfigureBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val bundle = intent.extras
        bundle?.let {
            printerType = it.getString(ConstantData.PRINTER_TYPE_INTENT).toString()
        }

        mobilePrinter = MobilePrinter.getInstance(this)
        mobilePrinter!!.setMobilePrinter()
        mobilePrinter!!.setListener(this)

        binding.btnRefresh.setOnClickListener {
            refreshConnection()
        }

        appLoader = MyAppLoader(this, resources)
        refreshConnection()

    }
    //endregion

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private fun refreshConnection(){
        val mPairedDevicesArrayAdapter = ArrayAdapter<String>(this, R.layout.device_name)

        binding.pairedDevices.adapter = mPairedDevicesArrayAdapter
        binding.pairedDevices.onItemClickListener = mDeviceClickListener

        var filter = IntentFilter(BluetoothDevice.ACTION_FOUND)
        registerReceiver(mReceiver, filter)

        filter = IntentFilter(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        registerReceiver(mReceiver, filter)

        mBtAdapter = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S){
            val bluetoothManager: BluetoothManager = applicationContext
                .getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            bluetoothManager.adapter
        }else{
            BluetoothAdapter.getDefaultAdapter()
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.BLUETOOTH_CONNECT
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    return
                }
            }
            val pairedDevices: Set<BluetoothDevice> = mBtAdapter?.bondedDevices!!

            // If there are paired devices, add each one to the ArrayAdapter
            if (pairedDevices.isNotEmpty()) {
                for (device in pairedDevices) {
                    mPairedDevicesArrayAdapter.add(
                        "${device.name}${device.address}".trimIndent()
                    )
                }
            } else {
                val noDevices: String =
                    resources.getText(R.string.none_paired).toString()
                mPairedDevicesArrayAdapter.add(noDevices)
            }
        } catch (e: RuntimeException) {
            Log.e("MainActivity", "BL Exception: " + e.message)
        }
    }

    //region onDestroy
    @SuppressLint("MissingPermission")
    override fun onDestroy() {
        super.onDestroy()
        try {
            // Make sure we're not doing discovery anymore
            if (mBtAdapter != null) {
                if (ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.BLUETOOTH_SCAN
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    return
                }
                mBtAdapter!!.cancelDiscovery()
            }
            // Unregister broadcast listeners
            unregisterReceiver(mReceiver)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }
//endregion

    //region App Loader
    private fun showLoader() {
        Handler(Looper.getMainLooper()).post {
            //appLoader.showLoader()
            binding.lnrProgress.visibility = View.VISIBLE
        }
    }

    private fun dismissLoader() {
        Handler(Looper.getMainLooper()).post { binding.lnrProgress.visibility = View.GONE }
    }
    //endregion

    //region mDeviceClickListener
    @SuppressLint("MissingPermission")
    private val mDeviceClickListener =
        AdapterView.OnItemClickListener { _, v, _, _ ->
            showLoader()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.BLUETOOTH_SCAN
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    dismissLoader()
                    Toast.makeText(
                        this,
                        "BLUETOOTH_SCAN PERMISSION IS NOT GRANTED!",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@OnItemClickListener
                }
            }
            try {
                mBtAdapter?.cancelDiscovery()
                // Get the device MAC address, which is the last 17 chars in the View
                val info = (v as TextView).text.toString()
                val address = info.substring(info.length - 17)
                val device = mBtAdapter?.getRemoteDevice(address)

                // MARK -- NEED TO SET UP THIS FOR DATAMAX PRINTER
                MainActivity.PRINTER_MAC = address
                if(printerType == EnumClass.PRINTER_TYPE.DATAMAX.toString()) {
                    if (device != null) {
                        Toast.makeText(
                            this,
                            "Connected to ${device.name}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    MainActivity.isPrinterBlueToothConnected = true
                    val intent = Intent()
                    setResult(RESULT_OK,intent)
                    finish()
                }else {
                    mobilePrinter!!.setConnection(device)
                }
            }catch (e:IllegalArgumentException){
                dismissLoader()
                Toast.makeText(
                    this,
                    e.message.toString(),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    //endregion

    //region mReceiver
    @Suppress("DEPRECATION")
    private val mReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context, intent: Intent) {
            try {
                val action = intent.action
                // When discovery finds a device
                if (BluetoothDevice.ACTION_FOUND == action) {
                    // Get the BluetoothDevice object from the Intent
                    val device =
                        intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)
                    // If it's already paired, skip it, because it's been listed already
                    if (ActivityCompat.checkSelfPermission(
                            this@PrinterConfigureActivity,
                            Manifest.permission.BLUETOOTH_CONNECT
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        return
                    }
                    if (device!!.bondState != BluetoothDevice.BOND_BONDED) {
                        mNewDevicesArrayAdapter!!.add(
                            """
                        ${device.name}
                        ${device.address}
                        """.trimIndent()
                        )

                        //RegisteredAttendeeFragment.dialog?.show()
                    }
                    // When discovery is finished, change the Activity title
                } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED == action) {
                    setProgressBarIndeterminateVisibility(false)
                    //setTitle(R.string.select_device);
                    if (mNewDevicesArrayAdapter!!.count == 0) {
                        val noDevices: String =
                            resources.getText(R.string.none_found).toString()
                        mNewDevicesArrayAdapter!!.add(noDevices)
                    }
                }
            } catch (e: RuntimeException) {
                e.printStackTrace()
            }
        }
    }

    override fun onConnectListener(connect: Boolean) {
        if(connect) {
            MainActivity.isPrinterBlueToothConnected = true
            val intent = Intent()
            setResult(RESULT_OK,intent)
            finish()
        }else binding.lnrProgress.visibility = View.GONE
    }


    //endregion
}