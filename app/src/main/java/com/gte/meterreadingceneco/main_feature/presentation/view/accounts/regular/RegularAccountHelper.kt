package com.gte.meterreadingceneco.main_feature.presentation.view.accounts.regular

import android.content.Context
import com.gte.meterreadingceneco.databinding.ActivityReadingAccountsBinding
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import javax.inject.Inject


interface IRegularAccountHelper {
    fun populateToUI(binding: ActivityReadingAccountsBinding, account: Account, context: Context)

}

class RegularAccountHelper @Inject constructor() : IRegularAccountHelper {
    override fun populateToUI(
        binding: ActivityReadingAccountsBinding,
        account: Account,
        context: Context
    ) {
        try {
            binding.tvMeterSerial.text = account.MeterSerialNo
            binding.tvAccName.text = account.ConsumerName
            binding.tvAccId.text = account.AccountID
            binding.tvClassification.text = account.SubClassification
            binding.tvAddress.text = account.ConnectionAddress
            if (account.IsChangeMeter){
                binding.tvPrevReading.text = account.InitialReading.toString()
            }else{
                binding.tvPrevReading.text = account.PrevReading.toString()
            }

            binding.tvMeterBrand.text = account.MeterBrand.toString()
            binding.tvSequenceNo.text = account.SequenceNo.toString()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}