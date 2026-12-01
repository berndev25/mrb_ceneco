package com.gte.meterreadingceneco.main_feature.presentation.util

import android.annotation.SuppressLint
import com.gte.meterreadingceneco.databinding.DownloadFragmentBinding

object DownloadHelperClass {
    @SuppressLint("SetTextI18n")
    fun resetViewText(binding: DownloadFragmentBinding){
        binding.tvDownloadRouteProgress.text = "0"
        binding.tvDownloadRatesProgress.text = "0"
        binding.progressBarDownload.progress = 0
        binding.tvDownloadPercentage.text = "0 of 0"
        binding.tvDownloadSeniorPolicyProgress.text = "0"
        binding.tvDownloadLifelineProgress.text = "0"
        binding.tvDownloadAveragingProgress.text = "0"
        binding.tvDownloadArrearsProgress.text = "0"
        binding.tvDownloadTownProgress.text = "0"
        binding.tvOmrTypeProgress.text = "0"
    }
}