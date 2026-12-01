package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gte.meterreadingceneco.main_feature.data.local.entity.PolicyEntity

@Dao
interface SeniorPolicyDao {
    @Insert
    suspend fun insertPolicy(policy: PolicyEntity)

    @Query("DELETE FROM account_policy")
    fun deletePolicy()

    @Query("DELETE FROM sqlite_sequence WHERE name = 'account_policy' ")
    fun clearKeysPolicy()

    @Query("SELECT * FROM account_policy WHERE Trim(sub_classification) LIKE :subClassification")
    fun getPolicy(subClassification:String):List<PolicyEntity>

    @Query("SELECT * FROM account_policy WHERE Trim(account_classification) LIKE :accClassification")
    suspend fun getPolicyAccClass(accClassification:String):List<PolicyEntity>
}