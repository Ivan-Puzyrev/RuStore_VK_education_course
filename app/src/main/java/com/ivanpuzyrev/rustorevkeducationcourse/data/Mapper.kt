package com.ivanpuzyrev.rustorevkeducationcourse.data

import com.ivanpuzyrev.rustorevkeducationcourse.data.api.AppDetailsDTO
import com.ivanpuzyrev.rustorevkeducationcourse.data.api.AppInfoDTO
import com.ivanpuzyrev.rustorevkeducationcourse.data.db.AppDetailsEntity
import com.ivanpuzyrev.rustorevkeducationcourse.data.db.AppEntity
import com.ivanpuzyrev.rustorevkeducationcourse.data.db.AppInfoEntity
import com.ivanpuzyrev.rustorevkeducationcourse.domain.AppDetails
import com.ivanpuzyrev.rustorevkeducationcourse.domain.App
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class Mapper @Inject constructor() {


    fun appDetailsDTOtoAppDetailsEntity(appDetailsDTO: AppDetailsDTO): AppDetailsEntity =
        AppDetailsEntity(
            appDetailsId = appDetailsDTO.id,
            appDetailsTitle = appDetailsDTO.name,
            appDetailsIconUrl = appDetailsDTO.iconUrl,
            appDetailsCategory = appDetailsDTO.category,
            developer = appDetailsDTO.developer,
            ageRating = appDetailsDTO.ageRating,
            size = appDetailsDTO.size,
            screenshotsUrls = appDetailsDTO.screenshotUrlList,
            appDetailsDescription = appDetailsDTO.description
        )

    fun appDetailsDTOtoAppDetails(appDetailsDTO: AppDetailsDTO): AppDetails =
        AppDetails(
            id = appDetailsDTO.id,
            title = appDetailsDTO.name,
            iconUrl = appDetailsDTO.iconUrl,
            category = appDetailsDTO.category,
            developer = appDetailsDTO.developer,
            ageRating = appDetailsDTO.ageRating,
            size = appDetailsDTO.size,
            screenshotsUrls = appDetailsDTO.screenshotUrlList,
            description = appDetailsDTO.description
        )

    fun appInfoDTOtoAppInfoEntity(appInfoDTO: AppInfoDTO): AppInfoEntity = AppInfoEntity(
        appInfoId = appInfoDTO.id,
        title = appInfoDTO.name,
        iconUrl = appInfoDTO.iconUrl,
        category = appInfoDTO.category,
        description = appInfoDTO.description
    )

    fun appInfoDTOtoAppInfo(appInfoDTO: AppInfoDTO): App = App(
        id = appInfoDTO.id,
        title = appInfoDTO.name,
        iconUrl = appInfoDTO.iconUrl,
        category = appInfoDTO.category,
        description = appInfoDTO.description
    )

    fun appDetailsEntityToAppDetails(appDetailsEntity: AppDetailsEntity): AppDetails =
        AppDetails(
            id = appDetailsEntity.appDetailsId,
            title = appDetailsEntity.appDetailsTitle,
            iconUrl = appDetailsEntity.appDetailsIconUrl,
            category = appDetailsEntity.appDetailsCategory,
            developer = appDetailsEntity.developer,
            ageRating = appDetailsEntity.ageRating,
            size = appDetailsEntity.size,
            screenshotsUrls = appDetailsEntity.screenshotsUrls,
            description = appDetailsEntity.appDetailsDescription,
            isInWishlist = appDetailsEntity.isInWishlist,
            isInstalled = appDetailsEntity.isInstalled
        )

    fun appEntityToApp(appEntity: AppEntity): App = App(
        id = appEntity.appInfoEntity.appInfoId,
        title = appEntity.appInfoEntity.title,
        iconUrl = appEntity.appInfoEntity.iconUrl,
        category = appEntity.appInfoEntity.category,
        description = appEntity.appInfoEntity.description,
        appDetails = if (appEntity.appDetailsEntity != null) appDetailsEntityToAppDetails(appEntity.appDetailsEntity) else null
    )
}