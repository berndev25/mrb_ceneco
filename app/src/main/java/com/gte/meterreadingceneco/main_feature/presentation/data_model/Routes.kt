package com.gte.meterreadingceneco.main_feature.presentation.data_model

import com.gte.meterreadingceneco.main_feature.data.local.entity.RoutesAssignmentEntity

data class Routes(
    var pID: Int,
    var ID: Int,
    var DeviceID: String,
    var ReaderID: String,
    var ReaderName: String,
    var TownCode: String,
    var RouteCode: String,
    var SequenceNoFrom: Int,
    var SequenceNoTo: Int,
    var SubClassification: String,
    var RateSched: String,
    var BillMonth: String,
    var Duedate: String,
    var ReadingDate: String,
    var ForDownloadReference: String,
    var TotalAccounts: Int,
    var ProcessStatus: String,
    var IsDownload: Int,
    var Extra1: String,
    val TotalNoofReadAcct: Int,
    val TotalKwh: Double,
    val TotalBillAmount: Double,
    val TotalNoofUnreadAacct: Int,
    val TotalNoNewConnection: Int,
    val RouteNameAndZone:String
) {
    fun toEntity(): RoutesAssignmentEntity {
        return RoutesAssignmentEntity(
            pID,
            ID,
            DeviceID,
            ReaderID,
            ReaderName,
            TownCode,
            RouteCode,
            SequenceNoFrom,
            SequenceNoTo,
            SubClassification,
            RateSched,
            BillMonth,
            Duedate,
            ReadingDate,
            ForDownloadReference,
            TotalAccounts,
            ProcessStatus,
            IsDownload,
            Extra1,
            TotalNoofReadAcct,
            TotalKwh,
            TotalBillAmount,
            TotalNoofUnreadAacct,
            TotalNoNewConnection,
            RouteNameAndZone
        )
    }
}
