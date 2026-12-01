package com.gte.meterreadingceneco.core

import android.content.Context
import com.gte.meterreadingceneco.core.interfaces.IAlertDialogCallback

open class AppAlertDialog {
   open fun unAuthorizedAlert(context: Context,callback: IAlertDialogCallback){}
}