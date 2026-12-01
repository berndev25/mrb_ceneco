package com.gte.meterreadingceneco.main_feature.data.repositories

import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadReadingModel
import com.gte.meterreadingceneco.main_feature.domain.repositories.IDataToUpload
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import javax.inject.Inject


class DataToUploadImpl @Inject constructor(): IDataToUpload {
    override fun dataToUpload(account: Account, route: Routes, requestType: String): UploadReadingModel {
        var lat = account.Latitude ?: "0.0"
        var longi = account.Longitude ?: "0.0"
        if (lat.isEmpty()) {
            lat = "0.00"
        }
        if (longi.isEmpty()) {
            longi = "0.00"
        }

        return UploadReadingModel(
            ID = account.pID,
            RequestType = requestType,
            ForDownloadReference = account.ForDownloadReference.toString(),
            ReaderID = route.ReaderID,
            DateRead = "",
            Duedate = account.DueDate!!,
            AreaCode = account.AreaCode.toString(),
            TownCode = account.TownCode.toString(),
            RouteCode = account.RouteCode.toString(),
            AccountID = account.AccountID.toString(),
            BillMonth = route.BillMonth,
            PeriodFrom = "",
            PeriodTo = "",
            DemandKW = account.DemandKW,
            Consumption = account.Consumption!!.toDouble(),
            TotalKwh = 0.00,
            PrevFinalReading = account.PrevFinalReading,
            CurrentReading = account.PresentReading!!.toDouble(),
            DemandKWReading = account.PresentDemandKWReading,
            CurrentExportReading = account.PresExportReading,
            ExportBillAmount = account.ExportBill,
            ForAveraging = false,
            REC = account.RecExport,
            Latitude = lat.toDouble(),
            Longitude = longi.toDouble(),
            ReasonCode = account.Remarks ?: "",
            IsCycleReading = account.IsCycleReading
        )
    }

}