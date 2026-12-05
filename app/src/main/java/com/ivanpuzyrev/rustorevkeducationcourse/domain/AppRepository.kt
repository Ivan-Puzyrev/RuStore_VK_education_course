package com.ivanpuzyrev.rustorevkeducationcourse.domain

import kotlinx.coroutines.flow.Flow

interface AppRepository {
    fun getApps(): Flow<Result<List<AppInfo>, DataError>>
    suspend fun getShowcaseApps(appId: String): Result<List<AppInfo>, DataError>
    fun getAppDetailsById(appId: String):  Flow<Result<AppDetails, DataError>>
    fun installApp(): Flow<Int>
    suspend fun toggleWishlistStatus(id: String)
}