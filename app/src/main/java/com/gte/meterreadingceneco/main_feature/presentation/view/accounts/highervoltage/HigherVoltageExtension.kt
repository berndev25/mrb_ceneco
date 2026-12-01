package com.gte.meterreadingceneco.main_feature.presentation.view.accounts.highervoltage

import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.util.FourDecimalPlaces
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.AccountsViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.AveragingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


fun BigLoadAccountsActivity.preValidation(
    isChangeMeter: Boolean,
    demandReading: String,
    readingText: String,
    account: Account
): Boolean {
    // region preValidation
    if(isChangeMeter) {
        val previousFinalText = binding.txtInputPrevFinalReading.editText?.text.toString()
        if(previousFinalText.isEmpty()) {
            showToast("Please input a previous final reading")
            return false
        }
    }

    if(rateScheduleViewModel.rateSchedule.isEmpty()) {
        showToast("Cannot generate bill, please ask your administrator.")
        return false
    }

    if (readingText.isEmpty()) {
        showToast("Please input a Reading")
        return false
    }

    if (demandReading.isEmpty()) {
        showToast("Please input demand Reading")
        return false
    }

    if (readingText.toDouble() < account.PrevReading) {
        helperClass.showDialogMessage(
            this,
            "Ops!!",
            "Please check your input reading again because account appears to be lower than the previous reading."
        )
        return false
    }

    if (demandReading.toDouble() < 0) {
        helperClass.showDialogMessage(
            this,
            "Ops!!",
            "Please check your input reading again because account appears to be lower than the previous reading."
        )
        return false
    }

    return true
    //endregion
}

fun BigLoadAccountsActivity.stopMeter(
    account: Account,
    averagingViewModel: AveragingViewModel,
    readingRemarksCode: String,
    accountViewModel: AccountsViewModel,
    helperClass: FourDecimalPlaces
) {
    //region STOP METER
    val allowAverage = myPreferences.getPrefBoolean(ConstantData.ALLOW_AVERAGING)
    if (allowAverage) {
        lifecycleScope.launch(Dispatchers.IO) {
            val averageResult = averagingViewModel.averageConsumption(account.AccountID!!)
            lifecycleScope.launch(Dispatchers.Main) {
                averageResult?.let { av ->
                    if(av.isValid) {
                        account.Consumption = av.average.toString()
                        val reading = account.PrevReading + av.average
                        account.PresentReading =
                            FourDecimalPlaces().decimalPlaces(
                                reading,
                                false
                            ).toString()
                        if (readingRemarksCode.isEmpty()) {
                            account.Remarks = ConstantData.STOP_METER_AVERAGING
                        }
                        lifecycleScope.launch(Dispatchers.IO) {
                            accountViewModel.updateAccount(account.toAccountEntity())
                        }
                        appLoader.dismissLoader()
                        prepareToLoadAccount()
                    }else{
                        appLoader.dismissLoader()
                        Snackbar.make(binding.tvRemarks,"No previous 3 months consumption available.",Snackbar.LENGTH_LONG).show()
                    }
                } ?: kotlin.run {
                    appLoader.dismissLoader()
                }
            }
        }
    } else {
        try {
            account.ReadingStatus =
                EnumClass.AccountEnumStatus.NOTFOUND.toString()
            if (readingRemarksCode.isEmpty()) {
                account.Remarks =
                    EnumClass.AccountEnumStatus.NOTFOUND.toString()
            }

            if (account.PresentReading!!.toDouble() < account.PrevReading) {
                account.Remarks = ConstantData.BELOW_PREVIOUS_READING
            }

            lifecycleScope.launch(Dispatchers.IO) {
                accountViewModel.updateAccount(account.toAccountEntity())
            }
            lifecycleScope.launch(Dispatchers.Main) {
                appLoader.dismissLoader()
                prepareToLoadAccount()
            }
        } catch (e: NumberFormatException) {
            lifecycleScope.launch(Dispatchers.Main) {
                appLoader.dismissLoader()
                helperClass.showDialogMessage(
                    this@stopMeter,
                    "Ops!!",
                    "Please check your input reading again because account appears to be lower than the previous reading."
                )
            }
        }
    }
    //endregion
}