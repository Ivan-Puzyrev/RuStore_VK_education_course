package com.ivanpuzyrev.rustorevkeducationcourse.data.db

import androidx.room.Embedded
import androidx.room.Relation

data class AppEntity(
    @Embedded val appInfoEntity: AppInfoEntity,
    @Relation(
        parentColumn = "appInfoId",
        entityColumn = "appDetailsId"
    )
    val appDetailsEntity: AppDetailsEntity?
)