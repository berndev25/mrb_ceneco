package com.gte.meterreadingceneco.main_feature.data

import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadFoundModel
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadNotFound
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadReadingModel
import com.gte.meterreadingceneco.main_feature.data.remote.dto.AccountsDto
import com.gte.meterreadingceneco.main_feature.data.remote.dto.ArrearsDto
import com.gte.meterreadingceneco.main_feature.data.remote.dto.AverageConsumptionDto
import com.gte.meterreadingceneco.main_feature.data.remote.dto.BasicResponseDto
import com.gte.meterreadingceneco.main_feature.data.remote.dto.FieldRemarksDto
import com.gte.meterreadingceneco.main_feature.data.remote.dto.LifeLineDto
import com.gte.meterreadingceneco.main_feature.data.remote.dto.OmrRequestTypeDto
import com.gte.meterreadingceneco.main_feature.data.remote.dto.PolicyDto
import com.gte.meterreadingceneco.main_feature.data.remote.dto.RateScheduleDto
import com.gte.meterreadingceneco.main_feature.data.remote.dto.RateSegmentDto
import com.gte.meterreadingceneco.main_feature.data.remote.dto.RoutesDto
import com.gte.meterreadingceneco.main_feature.data.remote.dto.ThresholdDto
import com.gte.meterreadingceneco.main_feature.data.remote.dto.TownDto
import com.gte.meterreadingceneco.tax_2306_2307.data.remote.dto.TaxCodeDto
import com.gte.meterreadingceneco.tax_2306_2307.data.remote.dto.TaxComponentDto
import retrofit2.http.*

interface BillingApi {
    @GET("/service-billing/route/assignment/accounts/fordownload?")
    suspend fun fetchAccounts(
        @Query("ForDownloadReference") forDownloadReference: String,
        @Query("page_no") pageNo: Int,
        @Query("page_size") page_size: Int,
        @Header("Authorization") token: String
    ): AccountsDto

    @GET("/service-billing/route/assignment?")
    suspend fun fetchRoutes(
        @Query("DeviceID") deviceID: String,
        @Query("ReaderID") readerID: String,
        @Query("page_no") pageNo: Int,
        @Query("page_size") pageSize: Int,
        @Header("Authorization") token: String
    ): RoutesDto

    @POST("/service-billing/route/assignment/download/{routeId}")
    suspend fun updateDownloadStatus(
        @Path("routeId") routeId: Int,
        @Header("Authorization") token: String
    ): BasicResponseDto

    @GET("/service-billing/rate/schedule?")
    suspend fun fetchRateSchedule(
        @Query("page_no") pageNo: Int,
        @Query("page_size") pageSize: Int,
        @Query("BillMonth") billMonth:String,
        @Query("RateStatus") rateStatus:String,
        @Header("Authorization") token: String
    ): RateScheduleDto
//@Query("AccountClassification") accountClassification:String,
    @GET("/service-billing/policy/billing?")
    suspend fun fetchPolicy(
        @Query("page_no") pageNo: Int,
        @Query("page_size") pageSize: Int,
        @Query("AccountClass") accountClassification:String,
        @Header("Authorization") token: String
    ): PolicyDto

    @GET("/service-billing/discount?")
    suspend fun fetchLifeLifePolicy(
        @Query("page_no") pageNo: Int,
        @Query("page_size") pageSize: Int,
        @Query("IsActive") isActive: String,
        @Query("Classification") accountClassification:String,
        @Header("Authorization") token: String
    ): LifeLineDto

    @GET("/service-billing/reference/data/town?")
    suspend fun fetchTowns(
        @Query("page_no") pageNo: Int,
        @Query("page_size") pageSize: Int,
        @Query("TownCode") townCode:String,
        @Header("Authorization") token: String
    ): TownDto

    @GET("/service-billing/reference/data/system/setup?TypeGroup=omr_request_type&page_no=1&page_size=100")
    suspend fun fetchOmrRequestType(
        @Header("Authorization") token: String
    ): OmrRequestTypeDto

    @GET("/service-billing/rate/segment?page_no=1&page_size=100&IsActive=1")
    suspend fun fetchRateSegment(
        @Header("Authorization") token: String
    ): RateSegmentDto
          //service-billing/reading/bsqb?IsLastThreeMonthsOnly=true&page_no=1&page_size=3
    @GET("/service-billing/reading/bsqb?IsLastThreeMonthsOnly=true")
    suspend fun fetchAveraging(
        @Query("AccountID") accountId:String,
        @Query("page_no") pageNo: Int,
        @Query("page_size") pageSize: Int,
        @Header("Authorization") token: String
    ): AverageConsumptionDto

    @GET("/service-billing/reading/bsqb?")
    suspend fun fetchArrears(
        @Query("AccountID") accountId:String,
        @Query("page_no") pageNo: Int,
        @Query("page_size") pageSize: Int,
        @Query("TxnStatus") txnStatus:String,
        @Header("Authorization") token: String
    ): ArrearsDto

    @GET("/service-billing/other/notfound/reasons?")
    suspend fun fetchFieldRemarks(
        @Query("page_no") pageNo: Int,
        @Query("page_size") pageSize: Int,
        @Header("Authorization") token: String
    ): FieldRemarksDto

    @POST("/service-billing/reading")
    suspend fun uploadReading(
        @Header("Authorization") token: String,
        @Body readingData: UploadReadingModel,
    ): BasicResponseDto

    @POST("/service-billing/reading/billing/validation")
    suspend fun uploadReadingForVerification(
        @Header("Authorization") token: String,
        @Body readingData: UploadReadingModel,
    ): BasicResponseDto
//service-billing/reading/meters/notfound
    @POST("/service-billing/reading/meters/notfound")
    suspend fun uploadNotFoundReading(
    @Header("Authorization") token: String,
    @Body readingData: UploadNotFound,
    ): BasicResponseDto
    @POST("/service-billing/reading/meters/captured")
    suspend fun uploadFoundReading(
        @Header("Authorization") token: String,
        @Body readingData: UploadFoundModel,
    ): BasicResponseDto

    @POST("/service-billing/route/assignment/read/{routeId}")
    suspend fun updateAssignmentRead(
        @Path("routeId") routeId: Int,
        @Header("Authorization") token: String
    ): BasicResponseDto
    @POST("/service-billing/route/assignment/upload/{routeId}")
    suspend fun updateAssignmentUpload(
        @Path("routeId") routeId: Int,
        @Header("Authorization") token: String
    ): BasicResponseDto
    @GET("/service-billing/threshold")
    suspend fun getThreshold(
        @Header("Authorization") token: String
    ): ThresholdDto

    //tax 2306 and 2307
    @GET("/service-billing/tax/code")
    suspend fun fetchTaxCode(
        @Header("Authorization") token: String,
        @Query("page_no") pageNo: Int,
        @Query("page_size") pageSize: Int
    ): TaxCodeDto
    @GET("/service-billing/tax/component")
    suspend fun fetchTaxComponent(
        @Header("Authorization") token: String,
        @Query("page_no") pageNo: Int,
        @Query("page_size") pageSize: Int
    ):TaxComponentDto
}

