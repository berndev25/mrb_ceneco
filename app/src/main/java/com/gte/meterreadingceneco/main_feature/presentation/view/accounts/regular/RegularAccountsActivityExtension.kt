package com.gte.meterreadingceneco.main_feature.presentation.view.accounts.regular

import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.DateToday
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.util.FourDecimalPlaces
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.AccountsViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.AveragingViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RateScheduleViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.RoutesViewModel
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.reading.ReadingResidentialVM

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

fun RegularAccountsActivity.stopMeter(
    account: Account,
    averagingViewModel: AveragingViewModel,
    readingResidentialVM: ReadingResidentialVM,
    routesViewModel: RoutesViewModel,
    accountsViewModel: AccountsViewModel,
    helperClass: FourDecimalPlaces,
    readingText: String
) {
    //region STOP METER
    DateToday().getDate()?.let { d ->
        account.DateRead = d
    }

    val allowAverage = myPreferences.getPrefBoolean(ConstantData.ALLOW_AVERAGING)
    if (allowAverage) {
        lifecycleScope.launch(Dispatchers.IO) {
            val averageResult = averagingViewModel.averageConsumption(account.AccountID!!)
            lifecycleScope.launch(Dispatchers.Main) {
                averageResult?.let { av ->
                    if (av.isValid) {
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

                        remarksData?.let { remark ->
                            if (remark.HasGenerateBill) {
                                readingResidentialVM.generateReading(
                                    account = account,
                                    routesViewModel = routesViewModel,
                                    remarksData = remarksData
                                )
                            } else {
                                lifecycleScope.launch(Dispatchers.IO) {
                                    accountsViewModel.updateAccount(account.toAccountEntity())
                                }
                            }
                        }
                    } else {
                        appLoader.dismissLoader()
                        Snackbar.make(
                            binding.tvRemarks, "No previous 3 months consumption available.",
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                } ?: kotlin.run {
                    appLoader.dismissLoader()
                }
            }
        }
    } else {
        // TAG TO NOT FOUND
        account.ReadingStatus = EnumClass.AccountEnumStatus.NOTFOUND.toString()
        if (readingRemarksCode.isEmpty()) {
            account.Remarks = EnumClass.AccountEnumStatus.NOTFOUND.toString()
        }
        if (readingText.isNotEmpty() && readingText.toDouble() < account.PrevReading) {
            account.Remarks = ConstantData.BELOW_PREVIOUS_READING
        }
        lifecycleScope.launch(Dispatchers.IO) {
            accountsViewModel.updateAccount(account.toAccountEntity())

            val newAccount = accountsViewModel.searchUnreadAccount(
                account.RouteCode.toString(),
                account.SequenceNo.toString().toInt()
            )
            lifecycleScope.launch(Dispatchers.Main) {
                newAccount?.let { ac ->
                    helperClass.startNewActivity(
                        context = this@stopMeter,
                        ac = ac,
                        fromHome = false
                    )
                }
            }
        }
    }
    //endregion
}

fun RegularAccountsActivity.changeMeter(
    account: Account,
    helperClass: FourDecimalPlaces,
    readingText: String
): Boolean {
    //region CHANGE METER
    if (readingText.toDouble() < account.InitialReading) {
        appLoader.dismissLoader()
        helperClass.showDialogMessage(
            this,
            "Ops!!",
            "Please check your input reading again because it appears to be lower than the previous reading."
        )

        return false
    }
    account.PresentReading = helperClass.decimalPlaces(readingText.toDouble(), false).toString()

    if (account.PrevFinalReading == 0.0) {
        val prevFinalReadingStr = binding.txtInputPrevFinalReading.editText?.text.toString()
        if (prevFinalReadingStr.toDouble() < account.PrevReading) {
            appLoader.dismissLoader()
            helperClass.showDialogMessage(
                this,
                "Ops!!",
                "Please check your inputted prev final reading again because it appears to be lower than the previous reading(${account.PrevReading} kwh)."
            )
            return false
        }

        //set new prev final reading input by reader
        account.PrevFinalReading = helperClass.decimalPlaces(prevFinalReadingStr.toDouble(), false)
    }
    val newConsumption = account.PresentReading!!.toDouble() - account.InitialReading
    //prevConsumption = PrevFinalReading - PrevReading
    val prevConsumption = account.PrevFinalReading - account.PrevReading
    consumption = newConsumption + prevConsumption
    return true
    //endregion
}

fun RegularAccountsActivity.regularMeter(
    account: Account,
    helperClass: FourDecimalPlaces,
    readingText: String
):Boolean {
    //region REGULAR METER
    if (readingText.toDouble() < account.PrevReading) {
        appLoader.dismissLoader()
        helperClass.showDialogMessage(
            this,
            "Ops!!",
            "Please check your input reading again because account appears to be lower than the previous reading."
        )
        return false
    }

    account.PresentReading =
        helperClass.decimalPlaces(readingText.toDouble(), false).toString()
    consumption = account.PresentReading!!.toDouble() - account.PrevReading

    return true
    //endregion
}

fun RegularAccountsActivity.preValidation(
    readingText: String,
    readingResidentialVM: ReadingResidentialVM,
    rateScheduleViewModel: RateScheduleViewModel
): Boolean{
    if (readingText.isEmpty()){
        toastMessage("Please input a Reading")
        return false
    }

    if(readingResidentialVM.isChangeMeter) {
        val isVisible = binding.txtInputPrevFinalReading.isVisible
        if(isVisible) {
            val previousFinalText = binding.txtInputPrevFinalReading.editText?.text.toString()
            if(previousFinalText.isEmpty()) {
                toastMessage("Please input a previous final reading")
                return false
            }
        }

    }

    if(rateScheduleViewModel.rateSchedule.isEmpty()) {
        toastMessage("Cannot generate bill, please ask your administrator.")
        return false
    }

    return true
}