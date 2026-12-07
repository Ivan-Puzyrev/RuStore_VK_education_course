package com.ivanpuzyrev.rustorevkeducationcourse.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "app_details_entities",
    foreignKeys =
        [ForeignKey(
            entity = AppInfoEntity::class,
            parentColumns = ["appInfoId"],
            childColumns = ["appDetailsId"],
            onDelete = ForeignKey.CASCADE
        )],
    indices = [Index(value = ["appDetailsId"], unique = true)]
    )
data class AppDetailsEntity(
    @PrimaryKey
    val appDetailsId: String,
    val appDetailsTitle: String,
    val appDetailsIconUrl: String,
    val appDetailsCategory: String,
    val developer: String,
    val ageRating: Int,
    val size: Double,
    val screenshotsUrls: List<String>,
    val appDetailsDescription: String,
    val isInWishlist: Boolean = false,
    val isInstalled: Boolean = false
)