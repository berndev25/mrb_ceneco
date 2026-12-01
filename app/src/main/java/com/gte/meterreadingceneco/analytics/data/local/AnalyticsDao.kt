package com.gte.meterreadingceneco.analytics.data.local

import androidx.room.Dao
import androidx.room.Query
import com.gte.meterreadingceneco.main_feature.data.local.entity.AccountsEntity
import com.gte.meterreadingceneco.main_feature.data.local.entity.RoutesAssignmentEntity


@Dao
interface AnalyticsDao {
    @Query("SELECT * FROM routes_assignment GROUP BY download_reference")
    suspend fun getAllAssignment():List<RoutesAssignmentEntity>
    @Query("SELECT * FROM accounts")
    suspend fun getAllAccounts():List<AccountsEntity>
}