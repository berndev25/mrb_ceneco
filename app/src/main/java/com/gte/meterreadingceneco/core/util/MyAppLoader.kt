package com.gte.meterreadingceneco.core.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import androidx.appcompat.app.AlertDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.gte.meterreadingceneco.R
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

@SuppressLint("NewApi", "UseCompatLoadingForDrawables")

class MyAppLoader(
    context: Context,
     resources: Resources
) {
    private var myDialog: MaterialAlertDialogBuilder
    private var alert: AlertDialog

    init {
        myDialog = MaterialAlertDialogBuilder(context)
        myDialog.setView(R.layout.app_loader_layout)
        myDialog.background = resources.getDrawable(R.color.md_theme_light_onPrimary,null)
        myDialog.setCancelable(false)
        alert = myDialog.create()
    }

    fun showLoader(){
        Handler(Looper.getMainLooper()).post {
            try {
                alert.show()
            }catch (e: WindowManager.BadTokenException) {
                e.printStackTrace()
            }
            catch (e: Exception){
                e.printStackTrace()
            }
        }

    }

    fun dismissLoader(){
        Handler(Looper.getMainLooper()).post {
            try {
                alert.dismiss()
            }catch (e: WindowManager.BadTokenException) {
                e.printStackTrace()
            }
            catch (e: Exception){
                e.printStackTrace()
            }
        }
    }
}