package com.ivanpuzyrev.rustorevkeducationcourse.domain

import kotlinx.coroutines.flow.Flow

interface AppRepository {
    suspend fun downloadApps(): Result<Unit, DataError>
    fun getApps(): Flow<List<App>>
    suspend fun getShowcaseApps(appId: String): List<App>
    fun getAppDetailsById(appId: String):  Flow<AppDetails>
    fun installApp(): Flow<Int>
    suspend fun toggleWishlistStatus(id: String)
}