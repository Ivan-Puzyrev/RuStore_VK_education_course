package com.ivanpuzyrev.rustorevkeducationcourse.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppInfo(appInfoEntity: AppInfoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppDetails(appDetailsEntity: AppDetailsEntity)

    @Transaction
    @Query("SELECT * FROM app_info_entities")
    fun getAppsFlow(): Flow<List<AppEntity>>

    @Transaction
    @Query("SELECT * FROM app_info_entities")
    fun getApps(): List<AppEntity>

    @Query("SELECT * FROM app_details_entities WHERE appDetailsId = :appDetailsId")
    fun getAppDetailsFlowById(appDetailsId: String): Flow<AppDetailsEntity>

    @Query("SELECT * FROM app_details_entities WHERE appDetailsId = :appDetailsId")
    fun getAppDetailsById(appDetailsId: String): AppDetailsEntity

    @Query("UPDATE app_details_entities SET isInWishlist = NOT isInWishlist WHERE appDetailsId = :appDetailsId")
    suspend fun toggleWishlistStatus(appDetailsId: String)

    @Query("UPDATE app_details_entities SET isInstalled = NOT isInstalled WHERE appDetailsId = :appDetailsId")
    suspend fun toggleInstalledStatus(appDetailsId: String)
}