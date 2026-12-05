package com.ivanpuzyrev.rustorevkeducationcourse.data

import com.ivanpuzyrev.rustorevkeducationcourse.data.api.AppListApi
import com.ivanpuzyrev.rustorevkeducationcourse.data.db.AppDAO
import com.ivanpuzyrev.rustorevkeducationcourse.data.utils.safeCall
import com.ivanpuzyrev.rustorevkeducationcourse.domain.AppDetails
import com.ivanpuzyrev.rustorevkeducationcourse.domain.AppInfo
import com.ivanpuzyrev.rustorevkeducationcourse.domain.AppRepository
import com.ivanpuzyrev.rustorevkeducationcourse.domain.DataError
import com.ivanpuzyrev.rustorevkeducationcourse.domain.Result
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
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

    override fun getApps(): Flow<Result<List<AppInfo>, DataError>> {
        return appDAO.getAppInfo()
            .map { appInfoEntities ->
                if (appInfoEntities.isEmpty()) {
                    val appInfoDTOsResult = safeCall { appListApi.loadAppList() }
                    when (appInfoDTOsResult) {
                        is Result.Failure -> Result.Failure(appInfoDTOsResult.error)
                        is Result.Success -> {
                            appInfoDTOsResult.data.forEach {
                                appDAO.insertAppInfo(mapper.appInfoDTOtoAppInfoEntity(it))
                            }
                            Result.Success(appInfoDTOsResult.data.map { mapper.appInfoDTOtoAppInfo(it) })
                        }
                    }
                } else Result.Success(appInfoEntities.map { mapper.appInfoEntityToAppInfo(it) })
            }.catch {
                Result.Failure(DataError.DataBase)
            }
    }

    override suspend fun getShowcaseApps(appId: String): Result<List<AppInfo>, DataError> {
        val appInfosFromDb = try {
            appDAO.getAppInfo()
        } catch (_: Exception) {
            return Result.Failure(DataError.DataBase)
        }
        return Result.Success(
            appInfosFromDb.first().shuffled().filter { it.id != appId }.take(12)
                .map { mapper.appInfoEntityToAppInfo(it) })
    }

    override fun getAppDetailsById(appId: String): Flow<Result<AppDetails, DataError>> {
        return appDAO.getAppDetailsById(appId)
            .map { appDetailsEntity ->
                if (appDetailsEntity == null) {
                    val appDetailsDTOsResult = safeCall { appListApi.loadAppDetailsById(appId) }
                    when (appDetailsDTOsResult) {
                        is Result.Failure -> Result.Failure(appDetailsDTOsResult.error)
                        is Result.Success -> {
                            appDAO.insertAppDetails(mapper.appDetailsDTOtoAppDetailsEntity(appDetailsDTOsResult.data))
                            Result.Success(mapper.appDetailsDTOtoAppDetails(appDetailsDTOsResult.data))
                        }
                    }
                } else Result.Success(mapper.appDetailsEntityToAppDetails(appDetailsEntity))
            }
    }

    override fun installApp(): Flow<Int> = flow {
        emit(0)
        delay(200.milliseconds)
        emit((30..60).random())
        delay(2.seconds)
        emit((75..90).random())
        delay(2.seconds)
        emit(99)
        delay(2.seconds)
        emit(100)
    }

}