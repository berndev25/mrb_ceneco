package com.gte.meterreadingceneco.core.util

import android.content.Context
import com.google.android.material.dialog.MaterialAlertDialogBuilder

object AppNotificationDialog {
    fun showMessageDialog(context: Context,title:String,message:String) {
        val dialog = MaterialAlertDialogBuilder(context)
        dialog.setTitle(title)
        dialog.setMessage(message)
        dialog.setCancelable(false)
        dialog.setPositiveButton("Ok") { d, _ ->
            d.dismiss()
        }
        dialog.show()
    }
}