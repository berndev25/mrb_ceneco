package com.gte.meterreadingceneco.printer.datamax.domain.usecases

import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.gte.meterreadingceneco.MainActivity
import honeywell.connection.ConnectionBase
import honeywell.connection.Connection_Bluetooth
import honeywell.printer.configuration.ez.FontList

class DatamaxPrinter(private val context:Context) {
    var conn: ConnectionBase? = null

    companion object {
        @SuppressLint("StaticFieldLeak")
        @Volatile
        private var INSTANCE: DatamaxPrinter? = null
        fun getInstance(context: Context) =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: DatamaxPrinter(context).also {
                    INSTANCE = it
                }
            }
    }

    fun blueToothConnect(): Boolean{
        android.os.Handler(Looper.getMainLooper()).run {
            try {
                conn?.let {
                    if(it.isActive){
                        if (!it.isOpen) {
                            it.open()
                        }

                        return true
                    }
                }

                conn = Connection_Bluetooth.createClient(MainActivity.PRINTER_MAC, false)
                //Open bluetooth socket
                conn?.let {
                    if (!it.isOpen) {
                        it.open()
                    }

                    return true
                } ?: Toast.makeText(context,"Connection is invalid.",Toast.LENGTH_LONG).show()
            }catch (e:Exception){
                e.printStackTrace()
            }
        }

        return false
    }

    fun printText(printData: ByteArray){
        conn?.let{
            //it.write(printData)
            var bytesWritten = 0
            var bytesToWrite = 1024
            val totalBytes: Int = printData.size
            var remainingBytes = totalBytes
            while (bytesWritten < totalBytes) {
                if (remainingBytes < bytesToWrite) bytesToWrite = remainingBytes

                //Send data, 1024 bytes at a time until all data sent
                it.write(printData, bytesWritten, bytesToWrite)
                bytesWritten += bytesToWrite
                remainingBytes -= bytesToWrite
            }
//
//            it.close()
            //getFonts()
        }
    }

    fun getFonts() {
        val fonlList = FontList(conn)
        val fonts = fonlList.fonts
        Log.e("Fonst",": $fonts")
    }

    fun constructText(leftText: String, rightText: String): String {
        val linechars = 55
        val padding: Int = linechars - leftText.length - rightText.length
        var paddingChar = " "
        for (i in 0 until padding) {
            paddingChar = "$paddingChar "
        }
        return leftText + paddingChar + rightText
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

    fun constructText47Space(leftText: String, rightText: String): String {
        val linechars = 47
        val padding: Int = linechars - leftText.length - rightText.length
        var paddingChar = " "
        for (i in 0 until padding) {
            paddingChar = "$paddingChar "
        }
        return leftText + paddingChar + rightText
    }
    fun constructText46(leftText:String,rightText:String):String{
        val linechars = 46
        val padding: Int = linechars - leftText.length - rightText.length
        var paddingChar = " "
        for (i in 0 until padding) {
            paddingChar = "$paddingChar "
        }

        return leftText + paddingChar + rightText
    }
}