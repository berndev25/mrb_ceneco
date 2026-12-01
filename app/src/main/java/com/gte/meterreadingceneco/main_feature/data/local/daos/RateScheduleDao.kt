package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesSchedulesEntity
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSegment


@Dao
interface RateScheduleDao {
    @Insert
    suspend fun insertRateSchedule(model: RatesSchedulesEntity)

    @Query("DELETE FROM rates_schedule")
    fun deleteRateSchedule()
    @Query("DELETE FROM sqlite_sequence WHERE name = 'rates_schedule' ")
    fun clearKeysRateSchedule()

    @Query("SELECT * FROM rates_schedule ORDER BY rate_segment_code, print_order")
    fun getRateScheduleLiveData():LiveData<List<RatesSchedulesEntity>>

    @Query("SELECT * FROM rates_schedule WHERE rate_code LIKE :rateCode AND account_classification LIKE :accountClassification AND TRIM(LOWER(rate_sched_type)) <> 'computed' ORDER BY rate_segment_code, print_order")
    suspend fun getRateSchedule(rateCode:String,accountClassification:String):List<RatesSchedulesEntity>

    @Query("SELECT rate_segment_code AS RateSegmentCode,rate_segment AS RateSegment,rate_component_details AS ComponentDetail FROM rates_schedule WHERE rate_code LIKE :rateCode AND account_classification LIKE :accountClassification AND TRIM(LOWER(rate_sched_type)) <> 'computed'  GROUP BY rate_segment Order BY rate_segment_code")
    fun getRateSegment(rateCode:String,accountClassification:String):List<RateSegment>

    @Query("SELECT * FROM rates_schedule WHERE rate_code LIKE :rateCode AND account_classification LIKE :accountClassification AND is_export ORDER BY print_order")
    suspend fun rateComponentSubjectToExport(rateCode:String,accountClassification:String):List<RatesSchedulesEntity>
    @Query("select * from rates_schedule group by account_classification")
    suspend fun getRateScheduleGroupByAccClassification():List<RatesSchedulesEntity>

}