package com.ivanpuzyrev.rustorevkeducationcourse.domain

import kotlinx.coroutines.flow.Flow

interface AppRepository {
    suspend fun downloadApps(): Result<Unit, DataError>
    fun getApps(): Flow<List<App>>
    fun getAppDetailsById(appId: String):  Flow<AppDetails>
    fun installApp(appId: String): Flow<Int>
    suspend fun deinstallApp(appId: String)
    suspend fun getShowcaseApps(appId: String): List<App>
    suspend fun toggleWishlistStatus(id: String)
}