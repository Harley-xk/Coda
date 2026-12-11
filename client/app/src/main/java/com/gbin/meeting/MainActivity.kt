/*
 * 作者: gbin
 * 创建: 2026-12-10
 *
 * 描述: 应用入口 Activity，承载 Compose 导航与共享状态
 */
package com.gbin.meeting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.gbin.meeting.ui.AppViewModel
import com.gbin.meeting.ui.navigation.AppNavHost
import com.gbin.meeting.ui.theme.MeetingTheme

class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MeetingTheme {
                AppNavHost(viewModel = appViewModel)
            }
        }
    }
}
