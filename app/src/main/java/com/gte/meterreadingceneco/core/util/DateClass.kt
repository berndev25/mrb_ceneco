package com.gte.meterreadingceneco.core.util

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import java.text.ParseException
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

open class DateClass {
    open fun getDate(): String? {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = Date()
        return dateFormat.format(date)
    }
    @SuppressLint("SimpleDateFormat")
    fun formatDate(oldPattern:String, newPattern:String, mDate:String):String{
        val dateFormatOld = SimpleDateFormat(
            oldPattern, Locale.getDefault()
        )

        val sourceDate: Date?
        try {
            sourceDate = dateFormatOld.parse(mDate)
        } catch (e: ParseException) {
            e.printStackTrace()
            Log.e("DateUtil","Date: ${e.message}")
            return "error date"
        }

        val targetFormat = SimpleDateFormat(newPattern)
        return targetFormat.format(sourceDate!!)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun createDueDate(date:String):String {
        val df = SimpleDateFormat(ConstantData.DATE_PATTERN_4, Locale.getDefault())
        val finalFormat = SimpleDateFormat(ConstantData.DATE_PATTERN_1, Locale.getDefault())

        val sourceDate: Date?
        try {
            sourceDate = df.parse(date)
            sourceDate?.let {
                val fDate = df.format(it)
                val formatter1 = DateTimeFormatter.ofPattern(ConstantData.DATE_PATTERN_4)
                val dateTime = LocalDate.parse(fDate, formatter1).plusDays(9)
                val df2 = SimpleDateFormat(ConstantData.DATE_PATTERN_5, Locale.getDefault())
                val dParse = df2.parse(dateTime.toString())
                return finalFormat.format(dParse!!)
            }
        } catch (e: ParseException) {
            e.printStackTrace()
            Log.e("DateUtil","Date: ${e.message}")
            return "error date"
        }

        return ""
    }

//    @RequiresApi(Build.VERSION_CODES.O)
//    fun dueDate(date:String):String {
//        val df = SimpleDateFormat(ConstantData.DATE_PATTERN_1, Locale.getDefault())
//
//        val sourceDate: Date?
//        try {
//            sourceDate = df.parse(date)
//            sourceDate?.let {
//                val fDate = df.format(it)
//                val formatter1 = DateTimeFormatter.ofPattern(ConstantData.DATE_PATTERN_3)
//                val dateTime = LocalDate.parse(fDate, formatter1)
//                val df2 = SimpleDateFormat(ConstantData.DATE_PATTERN_5, Locale.getDefault())
//                val dParse = df2.parse(dateTime.toString())
//                return df.format(dParse!!)
//            }
//        } catch (e: ParseException) {
//            e.printStackTrace()
//            Log.e("DateClass","dueDate: ${e.message}")
//            return "error date"
//        }
//
//        return ""
//    }

    fun isValidDate(date: String?): Boolean {
        var v = false
        @SuppressLint("SimpleDateFormat") val sdf = SimpleDateFormat("MM/dd/yyyy")
        try {
            date?.let {
                d ->
                val strDate = sdf.parse(d)
                if (Date().before(strDate)) {
                    v = true
                }
                val c = Date()
                val now = sdf.format(c.time)
                val senior = sdf.format(strDate?.time ?: "")
                val s = Integer.valueOf(senior.replace("/", ""))
                val n = Integer.valueOf(now.replace("/", ""))
                if (s == n) {
                    v = true
                }
            }
        } catch (e: ParseException) {
            e.printStackTrace()
            Log.e("DateClass", "isValidDate :${e.message}")
        }
        return v
    }

    @SuppressLint("SimpleDateFormat")
    fun changeDateFormat(sourceDateValue: String?): String? {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd")
        var sourceDate: Date? = null
        try {
            sourceDate = dateFormat.parse(sourceDateValue!!)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        val targetFormat = SimpleDateFormat("MM/dd/yyyy")
        return targetFormat.format(sourceDate!!)
    }
}


class TimeToday: DateClass(){
    override fun getDate(): String? {
        val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val date = Date()
        return dateFormat.format(date)
    }
    @SuppressLint("SimpleDateFormat")
    fun getTime(): String {
        val formattedTime: String = try {
            val date = Date()
            val sdf1 = SimpleDateFormat("hh:mm:ss a")
            sdf1.format(date)
        } catch (e: java.lang.Exception) {
            "Error system date"
        }
        return formattedTime
    }
    fun timeStamp(): String {
        val timestamp = System.currentTimeMillis()
        return timestamp.toString()
    }
}
class DateComplete: DateClass(){
    override fun getDate(): String? {
        val dateFormat = SimpleDateFormat("EEE d MMM yyyy HH:mm:ss", Locale.getDefault())
        val date = Date()
        return dateFormat.format(date)
    }
}
class DateToday: DateClass(){
    override fun getDate(): String? {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val date = Date()
        return dateFormat.format(date)
    }
    @SuppressLint("SimpleDateFormat")
    fun getSystemDate(pattern:String): String {
        val formattedTime: String = try {
            val date = Date()
            val sdf1 = SimpleDateFormat(pattern)
            sdf1.format(date)
        } catch (e: java.lang.Exception) {
            "Error system date"
        }
        return formattedTime
    }

    fun splitDate(dateRead:String):String {
        var date = ""
        if(dateRead.isNotEmpty()) {
            val dateReadArr = dateRead.split(" ")
            date = dateReadArr[0]
        }else{
            getDate()?.let {
                val dateReadArr = it.split(" ")
                date = dateReadArr[0]
            }
        }

        return date
    }
}


