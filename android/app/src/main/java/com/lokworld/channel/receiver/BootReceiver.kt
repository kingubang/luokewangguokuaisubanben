package com.lokworld.channel.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lokworld.channel.service.FloatWindowService

/**
 * 开机自启广播接收器
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // 可选：开机自动启动悬浮窗服务
            // FloatWindowService.show(context)
        }
    }
}
