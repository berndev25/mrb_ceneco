package com.gte.meterreadingceneco.main_feature.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes


@Entity(tableName = "routes_assignment")
data class RoutesAssignmentEntity(
    @PrimaryKey(autoGenerate = true) var pID: Int,
    @ColumnInfo(name = "row_id") var ID: Int,
    @ColumnInfo(name = "device_id") var DeviceID: String,
    @ColumnInfo(name = "reader_id") var ReaderID: String,
    @ColumnInfo(name = "reader_name") var ReaderName: String,
    @ColumnInfo(name = "town_code") var TownCode: String,
    @ColumnInfo(name = "route_code") var RouteCode: String,
    @ColumnInfo(name = "sequence_from") var SequenceNoFrom: Int,
    @ColumnInfo(name = "sequence_to") var SequenceNoTo: Int,
    @ColumnInfo(name = "sub_classification") var SubClassification: String,
    @ColumnInfo(name = "rate_sched") var RateSched: String,
    @ColumnInfo(name = "bill_month") var BillMonth: String,
    @ColumnInfo(name = "due_date") var Duedate: String,
    @ColumnInfo(name = "reading_date") var ReadingDate: String,
    @ColumnInfo(name = "download_reference") var ForDownloadReference: String,
    @ColumnInfo(name = "total_accounts") var TotalAccounts: Int,
    @ColumnInfo(name = "process_accounts") var ProcessStatus: String,
    @ColumnInfo(name = "is_download") var IsDownload: Int,
    @ColumnInfo(name = "account_classification") var Extra1: String,
    @ColumnInfo(name = "total_no_of_read_acct") var TotalNoofReadAcct: Int,
    @ColumnInfo(name = "total_kwh") var TotalKwh: Double,
    @ColumnInfo(name = "total_bill_amount") var TotalBillAmount: Double,
    @ColumnInfo(name = "total_no_of_unread_acct") var TotalNoofUnreadAacct: Int,
    @ColumnInfo(name = "total_no_new_connection") var TotalNoNewConnection: Int,
    @ColumnInfo(name = "route_name_zone") var Extra2: String
) {
    fun toRoutesData(): Routes {
        return Routes(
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
            Extra2
        )
    }
}