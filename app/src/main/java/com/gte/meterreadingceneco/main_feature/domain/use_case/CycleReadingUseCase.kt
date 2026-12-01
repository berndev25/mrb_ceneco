package com.gte.meterreadingceneco.main_feature.domain.use_case

import android.content.Context
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.gte.meterreadingceneco.main_feature.domain.util.ICycleReadingListener
import javax.inject.Inject

class CycleReadingUseCase @Inject constructor()
{
    fun isCycleReading(previousReading:Double,presentReading: Double): Boolean {

        if(presentReading < previousReading) {
            return true
        }
        return false

    }

    fun getMeterMaxDigit(previousReading:Double): Int {
        val split = previousReading.toString().split(".")
        return split[0].length
    }

    fun getCycleConsumption(previousReading: Double,presentReading: Double,maxDigit:Int) : Double {
        when(maxDigit){
            1 -> {
                return (9 - previousReading) + presentReading
            }

            2 -> {
                return (99 - previousReading) + presentReading
            }
            4 -> {
                return (9999 - previousReading) + presentReading
            }
            5 -> {
                return (99999 - previousReading) + presentReading
            }
            6 -> {
                return (999999 - previousReading) + presentReading
            }

            7 -> {
                return (9999999 - previousReading) + presentReading
            }

            8 -> {
                return (99999999 - previousReading) + presentReading
            }

            9 -> {
                return (999999999 - previousReading) + presentReading
            }

            10 -> {
                return (9999999999 - previousReading) + presentReading
            }
        }

        return 0.0
    }

    fun showCycleDialogMessage(context: Context, callback: ICycleReadingListener) {
        val dialog = MaterialAlertDialogBuilder(context)
        dialog.setTitle("Hi,")
        dialog.setMessage("is this cycle reading?")
        dialog.setCancelable(false)
        dialog.setPositiveButton("Yes") { d, _ ->
            d.dismiss()
          callback.isCycleListener(true)
        }
        dialog.setNegativeButton("No") { d, _ ->
            d.dismiss()
            callback.isCycleListener(false)
        }
        dialog.show()
    }
}