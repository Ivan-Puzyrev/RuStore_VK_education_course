package com.ivanpuzyrev.rustorevkeducationcourse.domain

import kotlinx.coroutines.flow.Flow

interface AppRepository {
    suspend fun downloadApps(): Result<Unit, DataError>
    fun getApps(): Flow<List<App>>
    fun getShowcaseApps(appId: String): List<App>
    fun getAppDetailsFlowById(appId: String):  Flow<AppDetails>
    fun getAppDetailsById(appId: String):  AppDetails
    fun installApp(appId: String): Flow<Int>
    suspend fun deinstallApp(appId: String)
    suspend fun toggleWishlistStatus(id: String)
}