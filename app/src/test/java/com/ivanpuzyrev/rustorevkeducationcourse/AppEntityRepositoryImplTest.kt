package com.ivanpuzyrev.rustorevkeducationcourse

import com.ivanpuzyrev.rustorevkeducationcourse.data.AppRepositoryImpl
import com.ivanpuzyrev.rustorevkeducationcourse.data.Mapper
import com.ivanpuzyrev.rustorevkeducationcourse.data.api.AppInfoDTO
import com.ivanpuzyrev.rustorevkeducationcourse.data.api.AppListApi
import com.ivanpuzyrev.rustorevkeducationcourse.data.db.AppDAO
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@RunWith(MockitoJUnitRunner::class)
class AppEntityRepositoryImplTest {

    private val appListApi: AppListApi = mock()
    private val appDAO: AppDAO = mock()
    private val mapper = Mapper()
    private val repository = AppRepositoryImpl(appListApi, appDAO, mapper)

    @Test
    fun `get app list EXPECT a one call of loadAppList`() = runTest {
        val mockedAppDTOList = createAppListDTO()
        whenever(appListApi.loadAppList()).thenReturn(mockedAppDTOList)
        repository.downloadApps()
        verify(appListApi).loadAppList()
    }

    @Test
    fun `install app EXPECT a list of progress from 0 to 100`() = runTest {
        val listOfProgress = repository.installApp("").toList()
        assert(listOfProgress.first() == 0 && listOfProgress.last() == 100)
    }

    private fun createAppListDTO() = listOf(
        AppInfoDTO(
            id = "first",
            name = "first",
            iconUrl = "https://example.com/first.png",
            category = "Games",
            description = "First App Info"
        ),
        AppInfoDTO(
            id = "second",
            name = "second",
            iconUrl = "https://example.com/second.png",
            category = "Games",
            description = "Second App Info"
        ),
        AppInfoDTO(
            id = "third",
            name = "third",
            iconUrl = "https://example.com/third.png",
            category = "Games",
            description = "Third App Info"
        )
    )
}