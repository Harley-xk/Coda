package com.gbin.meeting

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class MeetingApplicationTest {
    @Test
    fun `应用启动时应完成依赖容器初始化`() {
        val application = RuntimeEnvironment.getApplication() as MeetingApplication

        assertThat(application.container.logger).isNotNull()
        assertThat(application.container.clock).isNotNull()
        assertThat(application.container.dispatchers).isNotNull()
    }
}
