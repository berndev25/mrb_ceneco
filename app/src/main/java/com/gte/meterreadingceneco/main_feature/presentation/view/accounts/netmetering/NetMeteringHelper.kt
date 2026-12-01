package com.gte.meterreadingceneco.main_feature.presentation.view.accounts.netmetering

import com.gte.meterreadingceneco.databinding.ActivityNetMeteringBinding
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import javax.inject.Inject


interface INetMeteringHelper {
    fun populateToUI(binding: ActivityNetMeteringBinding, account: Account)
}

class NetMeteringHelper @Inject constructor() : INetMeteringHelper {
    override fun populateToUI(binding: ActivityNetMeteringBinding, account: Account) {
        binding.tvMeterSerial.text = account.MeterSerialNo.toString()
        binding.tvAccName.text = account.ConsumerName.toString()
        binding.tvAccId.text = account.AccountID.toString()
        binding.tvClassification.text = account.SubClassification.toString()
        binding.tvAddress.text = account.ConnectionAddress.toString()
        if(account.IsChangeMeter){
            binding.tvPrevReading.text = account.InitialReading.toString()
        }else{
            binding.tvPrevReading.text = account.PrevReading.toString()
        }

        binding.txtPrevExportReading.editText?.setText(account.PrevExportReading.toString())
        binding.tvMeterBrand.text = account.MeterBrand.toString()
        binding.tvSequenceNo.text = account.SequenceNo.toString()
    }
}