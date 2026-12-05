package com.ivanpuzyrev.rustorevkeducationcourse.domain

data class App(
    val id: String,
    val title: String,
    val iconUrl: String,
    val category: String,
    val description: String,
    val appDetails: AppDetails? = null
)
