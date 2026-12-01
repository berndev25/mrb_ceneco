package com.gte.meterreadingceneco.main_feature.domain.repositories

import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadReadingModel
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes

interface IDataToUpload {
    fun dataToUpload(account:Account, route: Routes, requestType: String): UploadReadingModel
}