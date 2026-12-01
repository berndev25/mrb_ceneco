package com.gte.meterreadingceneco.printer.woosim.domain.usecase

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.util.Log
import android.view.Display.Mode
import android.widget.Toast
import com.gte.meterreadingceneco.MainActivity
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.core.util.BluetoothPrintService
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.domain.util.IConnectPrinter
import com.woosim.printer.WoosimBarcode
import com.woosim.printer.WoosimCmd
import com.woosim.printer.WoosimService
import java.io.ByteArrayOutputStream
import java.io.UnsupportedEncodingException

class MobilePrinter (context: Context) {

    companion object {
        @SuppressLint("StaticFieldLeak")
        private var mobilePrinter: MobilePrinter? = null
        private var cardData: ByteArray? = null
        var mWoosim: WoosimService? = null
        var mPrintService: BluetoothPrintService? = null

        @Synchronized
        fun getInstance(c: Context?): MobilePrinter? {
            if (mobilePrinter == null) {
                mobilePrinter = MobilePrinter(c!!)
            }
            return mobilePrinter
        }
    }

    private var printerListener: IConnectPrinter? = null
    private val mContext = context

    fun setListener(printerListener: IConnectPrinter?) {
        this.printerListener = printerListener
    }

    fun setMobilePrinter(){
        if (mPrintService == null)
        {
            mPrintService = BluetoothPrintService(printerHandler)
        }
    }

    fun printText(text: String?,alignment:Int) {
        try {
            val txt = text!!.toByteArray(charset("US-ASCII"))
            val byteStream = ByteArrayOutputStream()
            byteStream.write(WoosimCmd.setTextAlign(alignment))
            byteStream.write(WoosimCmd.setCharacterSpace(3))
            byteStream.write(txt)
            byteStream.write(WoosimCmd.printData())
            sendData(WoosimCmd.initPrinter())
            sendData(byteStream.toByteArray())
        } catch (e: UnsupportedEncodingException) {
            e.printStackTrace()
        }
    }

    fun printText(text: String?,alignment:Int,space:Int) {
        try {
            val txt = text!!.toByteArray(charset("US-ASCII"))
            val byteStream = ByteArrayOutputStream()
            byteStream.write(WoosimCmd.setTextAlign(alignment))
            byteStream.write(WoosimCmd.setCharacterSpace(space))
            byteStream.write(txt)
            byteStream.write(WoosimCmd.printData())
            sendData(WoosimCmd.initPrinter())
            sendData(byteStream.toByteArray())
        } catch (e: UnsupportedEncodingException) {
            e.printStackTrace()
        }
    }

    fun cutPaper() {
        try {
            val txt = "-".toByteArray(charset("US-ASCII"))
            val byteStream = ByteArrayOutputStream()
            //byteStream.write(WoosimCmd.setTextAlign(alignment))
            //byteStream.write(WoosimCmd.setCharacterSpace(3))
            byteStream.write(txt)
            byteStream.write(WoosimCmd.printData())
            sendData(WoosimCmd.cutPaper(Mode.CONTENTS_FILE_DESCRIPTOR))
            sendData(byteStream.toByteArray())
        } catch (e: UnsupportedEncodingException) {
            e.printStackTrace()
        }
    }

    fun printextWith(leftText:String,rightText:String,alignment: Int,spacing:Int){
        // 2inch = 384, 3inch = 576, 4inch = 832
        val linechars = 47
        val padding: Int = linechars - leftText.length - rightText.length
        var paddingChar = " "
        for (i in 0 until padding) {
            paddingChar = "$paddingChar "
        }

        val text = leftText + paddingChar + rightText
        try {
            val txt = text.toByteArray(charset("US-ASCII"))
            val byteStream = ByteArrayOutputStream()
            byteStream.write(WoosimCmd.setTextAlign(alignment))
            byteStream.write(WoosimCmd.setCharacterSpace(spacing))
            byteStream.write(txt)
            byteStream.write(WoosimCmd.printData())
            sendData(WoosimCmd.initPrinter())
            sendData(byteStream.toByteArray())
        } catch (e: UnsupportedEncodingException) {
            e.printStackTrace()
        }
    }
    fun constructText30Space(leftText: String, rightText: String): String {
        val linechars = 30
        val padding: Int = linechars - leftText.length - rightText.length
        var paddingChar = " "
        for (i in 0 until padding) {
            paddingChar = "$paddingChar "
        }
        return leftText + paddingChar + rightText
    }


    private fun sendData(data: ByteArray) {
        // Check that we're actually connected before trying printing
        val printerState:Int = mPrintService!!.state
        val stateConnected:Int = BluetoothPrintService.STATE_CONNECTED
        if (printerState != stateConnected) {
            Toast.makeText(mContext, R.string.not_connected, Toast.LENGTH_SHORT).show()
            return
        }
        // Check that there's actually something to send
        if (data.isNotEmpty()) mPrintService!!.write(data)
    }

    fun boldPrintText(text: String?,alignment:Int) {

        try {
            val txt  = text!!.toByteArray(charset("US-ASCII"))
            val byteStream = ByteArrayOutputStream()
            byteStream.write(WoosimCmd.setTextStyle(true, false, false, 2, 1))
            byteStream.write(WoosimCmd.setTextAlign(alignment))
            byteStream.write(WoosimCmd.setCharacterSpace(1))
            byteStream.write(txt)
            byteStream.write(WoosimCmd.printData())
            sendData(WoosimCmd.initPrinter())
            sendData(byteStream.toByteArray())
        } catch (e: UnsupportedEncodingException) {
            e.printStackTrace()
        }
    }

    fun printextBoldWith(leftText:String,rightText:String,alignment: Int,spacing:Int,boldness:Int){
        val linechars = 47
        val padding: Int = linechars - leftText.length - rightText.length
        var paddingChar = " "
        for (i in 0 until padding) {
            paddingChar = "$paddingChar "
        }

        val text = leftText + paddingChar + rightText
        try {
            val txt = text.toByteArray(charset("US-ASCII"))
            val byteStream = ByteArrayOutputStream()
            byteStream.write(WoosimCmd.setTextStyle(true, false, false, boldness, 1))
            byteStream.write(WoosimCmd.setTextAlign(alignment))
            byteStream.write(WoosimCmd.setCharacterSpace(spacing))
            byteStream.write(txt)
            byteStream.write(WoosimCmd.printData())
            sendData(WoosimCmd.initPrinter())
            sendData(byteStream.toByteArray())
        } catch (e: UnsupportedEncodingException) {
            e.printStackTrace()
        }

    }

    fun boldPrintTextFont2(text: String?,alignment:Int,spacing:Int) {

        try {
            val txt  = text!!.toByteArray(charset("US-ASCII"))
            val byteStream = ByteArrayOutputStream()
            byteStream.write(WoosimCmd.setTextStyle(true, false, false, 1, 1))
            byteStream.write(WoosimCmd.setTextAlign(alignment))
            byteStream.write(WoosimCmd.setCharacterSpace(spacing))
            byteStream.write(txt)
            byteStream.write(WoosimCmd.printData())
            sendData(WoosimCmd.initPrinter())
            sendData(byteStream.toByteArray())
        } catch (e: UnsupportedEncodingException) {
            e.printStackTrace()
        }
    }

    fun printTextWith(text:String,alignment: Int,spacing:Int,boldness:Int){
        try {
            val txt = text.toByteArray(charset("US-ASCII"))
            val byteStream = ByteArrayOutputStream()
            byteStream.write(WoosimCmd.setTextStyle(true, false, false, boldness, 1))
            byteStream.write(WoosimCmd.setTextAlign(alignment))
            byteStream.write(WoosimCmd.setCharacterSpace(spacing))
            byteStream.write(txt)
            byteStream.write(WoosimCmd.printData())
            sendData(WoosimCmd.initPrinter())
            sendData(byteStream.toByteArray())
        } catch (e: UnsupportedEncodingException) {
            e.printStackTrace()
        }

    }

    fun printBarCode(codeText: String) {
        try {
            val accBarcode = codeText.toByteArray()
            val code128 = WoosimBarcode.createBarcode(WoosimBarcode.CODE128,6, 60, true, accBarcode)
            val byteStream = ByteArrayOutputStream()
            byteStream.write(code128)
            byteStream.write(WoosimCmd.printData())
            sendData(WoosimCmd.initPrinter())
            sendData(byteStream.toByteArray())
        } catch (e: UnsupportedEncodingException) {
            e.printStackTrace()
        }
    }

    fun finishPrint(){
        cardData = null
    }

    fun setConnection( device: BluetoothDevice?) {
        mPrintService?.connect(device,true)
    }

    @Suppress("UNCHECKED_CAST")
    private var printerHandler: Handler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            when (msg.what) {

                ConstantData.MESSAGE_DEVICE_NAME -> {
                    // save the connected device's name
                    val mConnectedDeviceName = msg.data.getString(ConstantData.DEVICE_NAME)
                    printerListener?.onConnectListener(true)
                    Toast.makeText(
                        context,
                        "Connected to $mConnectedDeviceName",
                        Toast.LENGTH_LONG
                    ).show()
                    //redrawMenu()
                }
                ConstantData.MESSAGE_TOAST ->{
                    MainActivity.isPrinterBlueToothConnected = false
                    printerListener?.onConnectListener(false)
                    Toast.makeText(
                        context,
                        msg.data.getInt(ConstantData.TOAST),
                        Toast.LENGTH_LONG
                    ).show()
                }
                ConstantData.MESSAGE_READ -> mWoosim?.processRcvData(msg.obj as ByteArray, msg.arg1)
                WoosimService.MESSAGE_PRINTER -> if (msg.arg1 == WoosimService.MSR) {
                    if (msg.arg2 == 0) {
                        Toast.makeText(context, "MSR reading failure", Toast.LENGTH_SHORT)
                            .show()
                    } else {
                        val track = msg.obj as Array<ByteArray?>
                        if (track[0] != null) {
                            val str = String(track[0]!!)
                            Log.e("MainActivity", "track-0:$str")
                            //mTrack1View.setText(str)
                        }
                        if (track[1] != null) {
                            val str = String(track[1]!!)
                            Log.e("MainActivity", "track-1:$str")
                            //mTrack2View.setText(str)
                        }
                        if (track[2] != null) {
                            val str = String(track[2]!!)
                            Log.e("MainActivity", "track-2:$str")
                            //mTrack3View.setText(str)
                        }
                    }
                }
            }
        }
    }
}