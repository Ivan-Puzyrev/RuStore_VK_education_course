package com.ivanpuzyrev.rustorevkeducationcourse.data

import com.ivanpuzyrev.rustorevkeducationcourse.data.api.AppListApi
import com.ivanpuzyrev.rustorevkeducationcourse.data.db.AppDAO
import com.ivanpuzyrev.rustorevkeducationcourse.data.utils.safeCall
import com.ivanpuzyrev.rustorevkeducationcourse.domain.AppDetails
import com.ivanpuzyrev.rustorevkeducationcourse.domain.App
import com.ivanpuzyrev.rustorevkeducationcourse.domain.AppRepository
import com.ivanpuzyrev.rustorevkeducationcourse.domain.DataError
import com.ivanpuzyrev.rustorevkeducationcourse.domain.Result
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@Singleton
class AppRepositoryImpl @Inject constructor(
    private val appListApi: AppListApi,
    private val appDAO: AppDAO,
    private val mapper: Mapper
) : AppRepository {

    override suspend fun toggleWishlistStatus(id: String) {
        appDAO.toggleWishlistStatus(id)
    }

    override suspend fun downloadApps(): Result<Unit, DataError> {
        val appInfoDTOsResult = safeCall { appListApi.loadAppList() }
        return when (appInfoDTOsResult) {
            is Result.Failure -> appInfoDTOsResult
            is Result.Success -> {
                val appDetailsDownloadResult = coroutineScope {
                    val resultsDeferred = mutableListOf<Deferred<Result<Unit, DataError>>>()
                    appInfoDTOsResult.data.forEach {
                        resultsDeferred.add(async {
                            try {
                                appDAO.insertAppInfo(mapper.appInfoDTOtoAppInfoEntity(it))
                                val appDetailsDTOsResult =
                                    safeCall { appListApi.loadAppDetailsById(it.id) }
                                when (appDetailsDTOsResult) {
                                    is Result.Failure -> Result.Failure(appDetailsDTOsResult.error)
                                    is Result.Success -> {
                                        appDAO.insertAppDetails(
                                            mapper.appDetailsDTOtoAppDetailsEntity(
                                                appDetailsDTOsResult.data
                                            )
                                        )
                                        Result.Success(Unit)
                                    }
                                }
                            } catch (_: Exception) {
                                Result.Failure(DataError.DataBase)
                            }
                        })
                    }
                    resultsDeferred.awaitAll()
                }
                if (appDetailsDownloadResult.all { it is Result.Success }) Result.Success(Unit) else appDetailsDownloadResult.first { it is Result.Failure }
            }
        }
    }

    override fun getApps(): Flow<List<App>> = appDAO.getAppsFlow().map { appInfoEntities ->
        appInfoEntities.map { mapper.appEntityToApp(it) }
    }

    override fun getShowcaseApps(appId: String): List<App> {
        return appDAO.getApps().shuffled().filter { it.appInfoEntity.appInfoId != appId }
            .take(12)
            .map { mapper.appEntityToApp(it) }
    }

    override fun getAppDetailsFlowById(appId: String): Flow<AppDetails> =
        appDAO.getAppDetailsFlowById(appId)
            .map { appDetailsEntity ->
                mapper.appDetailsEntityToAppDetails(appDetailsEntity)
            }

    override fun getAppDetailsById(appId: String): AppDetails {
        return mapper.appDetailsEntityToAppDetails(appDAO.getAppDetailsById(appId))
    }

    override fun installApp(appId: String): Flow<Int> = flow {
        emit(0)
        delay(100.milliseconds)
        emit((30..60).random())
        delay(1.seconds)
        emit((75..90).random())
        delay(1.seconds)
        emit(99)
        delay(1.seconds)
        appDAO.toggleInstalledStatus(appId)
        emit(100)
    }

    override suspend fun deinstallApp(appId: String) {
        appDAO.toggleInstalledStatus(appId)
    }
}