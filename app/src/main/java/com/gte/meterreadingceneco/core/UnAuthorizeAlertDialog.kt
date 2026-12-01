package com.gte.meterreadingceneco.core

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.gte.meterreadingceneco.core.interfaces.IAlertDialogCallback
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.presentation.view.LoginActivity
import javax.inject.Inject


class UnAuthorizeAlertDialog @Inject constructor(): AppAlertDialog() {
    override fun unAuthorizedAlert(context: Context,callback: IAlertDialogCallback) {
        Handler(Looper.getMainLooper()).post {
            val dialog = MaterialAlertDialogBuilder(context)
            dialog.setTitle("Oops!!!")
            dialog.setMessage("Sorry you are unauthorized to connect server this time, it requires you to login.")
            dialog.setCancelable(false)
            dialog.setPositiveButton("LOGIN") { d, _ ->
                d.dismiss()
                callback.onAlertDialogCallback()
            }
            dialog.show()
        }
    }
}