package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadReadingModel
import com.gte.meterreadingceneco.main_feature.domain.use_case.ReadingToUploadUseCase
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ReadingToUploadVM @Inject constructor(
    private val useCase: ReadingToUploadUseCase
): ViewModel()
{
    fun dataToUpload(account: Account, route: Routes, requestType: String): UploadReadingModel = useCase.dataToUpload(account, route, requestType)
}