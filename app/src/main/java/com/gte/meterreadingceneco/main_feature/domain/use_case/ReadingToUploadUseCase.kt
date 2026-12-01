package com.gte.meterreadingceneco.main_feature.domain.use_case

import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadReadingModel
import com.gte.meterreadingceneco.main_feature.domain.repositories.IDataToUpload
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import javax.inject.Inject

class ReadingToUploadUseCase @Inject constructor(
    private val repository:IDataToUpload
    )
{
    fun dataToUpload(account: Account, route: Routes, requestType: String): UploadReadingModel = repository.dataToUpload(account, route, requestType)
}