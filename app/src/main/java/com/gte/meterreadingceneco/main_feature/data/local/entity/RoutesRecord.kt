package com.gte.meterreadingceneco.main_feature.data.local.entity

data class RoutesRecord(
    val BillMonth: String,
    val CreatedBy: String,
    val CreatedDate: String,
    val DeviceID: String,
    val Duedate: String,
    val Extra1: String, //account_classification
    val Extra2: String,
    val Extra3: String,
    val Extra4: String,
    val ForDownloadReference: String,
    val ID: Int,
    val IsDownload: Int,
    val IsRead: Int,
    val Notes1: String,
    val Notes2: String,
    val Notes3: String,
    val Notes4: String,
    val ProcessStatus: String,
    val RateSched: String,
    val ReaderID: String,
    val ReaderName: String,
    val ReadingDate: String,
    val RouteCode: String,
    val SequenceNoFrom: Int,
    val SequenceNoTo: Int,
    val SubClassification: String,
    val TotalAccounts: Int,
    val TownCode: String,
    val UpdatedBy: String,
    val UpdatedDate: String,
    val TotalNoofReadAcct: Int,
    val TotalKwh: Double,
    val TotalBillAmount: Double,
    val TotalNoofUnreadAacct: Int,
    val TotalNoNewConnection: Int
) {
    fun toRoutesEntity():RoutesAssignmentEntity {
        return  RoutesAssignmentEntity(
            pID = 0,
            ID = ID,
            DeviceID = DeviceID,
            ReaderID = ReaderID,
            ReaderName = ReaderName,
            TownCode = TownCode,
            RouteCode = RouteCode ,
            SequenceNoFrom = SequenceNoFrom,
            SequenceNoTo = SequenceNoTo,
            SubClassification = SubClassification,
            RateSched = RateSched,
            BillMonth = BillMonth,
            Duedate = Duedate,
            ReadingDate = ReadingDate,
            ForDownloadReference = ForDownloadReference,
            TotalAccounts = TotalAccounts,
            ProcessStatus = ProcessStatus,
            IsDownload = IsDownload,
            Extra1 = Extra1, //account_classification
            TotalNoofReadAcct = TotalNoofReadAcct,
            TotalKwh = TotalKwh,
            TotalBillAmount = TotalBillAmount,
            TotalNoofUnreadAacct = TotalNoofUnreadAacct,
            TotalNoNewConnection = TotalNoNewConnection,
            Extra2 = Extra2 //raoute name and zone code
        )
    }
}