package com.lokworld.channel.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.ImageView
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import com.lokworld.channel.LokWorldApp
import com.lokworld.channel.R
import com.lokworld.channel.ui.MainActivity

/**
 * 悬浮窗服务
 * 用于在游戏等应用中显示悬浮窗，提供快捷查询功能
 */
class FloatWindowService : LifecycleService() {

    private lateinit var windowManager: WindowManager
    private var floatBubble: View? = null
    private var floatPanel: View? = null
    private var isPanelShowing = false

    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotification()
        startForeground(LokWorldApp.NOTIFICATION_ID, createNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        when (intent?.action) {
            ACTION_SHOW -> showFloatBubble()
            ACTION_HIDE -> hideFloatBubble()
            ACTION_TOGGLE -> toggleFloatPanel()
            ACTION_STOP -> {
                hideFloatBubble()
                stopSelf()
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    override fun onDestroy() {
        hideFloatBubble()
        super.onDestroy()
    }

    /**
     * 创建前台通知
     */
    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, LokWorldApp.NOTIFICATION_CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_content))
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    /**
     * 显示悬浮球
     */
    private fun showFloatBubble() {
        if (floatBubble != null) return

        val layoutParams = WindowManager.LayoutParams().apply {
            type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }
            format = PixelFormat.RGBA_8888
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            width = dpToPx(48)
            height = dpToPx(48)
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 200
        }

        floatBubble = LayoutInflater.from(this).inflate(R.layout.layout_float_bubble, null).apply {
            setOnTouchListener(FloatBubbleTouchListener(layoutParams))
            setOnClickListener {
                toggleFloatPanel()
            }
        }

        try {
            windowManager.addView(floatBubble, layoutParams)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 隐藏悬浮球
     */
    private fun hideFloatBubble() {
        floatBubble?.let {
            try {
                windowManager.removeView(it)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            floatBubble = null
        }
        hideFloatPanel()
    }

    /**
     * 切换悬浮面板显示
     */
    private fun toggleFloatPanel() {
        if (isPanelShowing) {
            hideFloatPanel()
        } else {
            showFloatPanel()
        }
    }

    /**
     * 显示悬浮面板
     */
    private fun showFloatPanel() {
        if (floatPanel != null) return

        val bubbleParams = floatBubble?.layoutParams as? WindowManager.LayoutParams
        val x = bubbleParams?.x ?: 0
        val y = bubbleParams?.y ?: 200

        val panelParams = WindowManager.LayoutParams().apply {
            type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }
            format = PixelFormat.RGBA_8888
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            width = dpToPx(300)
            height = dpToPx(400)
            gravity = Gravity.TOP or Gravity.START
            this.x = x
            this.y = y
        }

        floatPanel = LayoutInflater.from(this).inflate(R.layout.layout_float_panel, null).apply {
            // 关闭按钮
            findViewById<ImageView>(R.id.btn_close)?.setOnClickListener {
                hideFloatPanel()
            }

            // 最小化按钮
            findViewById<ImageView>(R.id.btn_minimize)?.setOnClickListener {
                hideFloatPanel()
            }

            // 打开主界面按钮
            findViewById<ImageView>(R.id.btn_open)?.setOnClickListener {
                hideFloatPanel()
                openMainActivity()
            }

            // 宠物查询按钮
            findViewById<ImageView>(R.id.btn_pet)?.setOnClickListener {
                hideFloatPanel()
                openMainActivity("pet")
            }

            // 论坛按钮
            findViewById<ImageView>(R.id.btn_forum)?.setOnClickListener {
                hideFloatPanel()
                openMainActivity("forum")
            }

            // 聊天按钮
            findViewById<ImageView>(R.id.btn_chat)?.setOnClickListener {
                hideFloatPanel()
                openMainActivity("chat")
            }
        }

        try {
            windowManager.addView(floatPanel, panelParams)
            isPanelShowing = true
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 隐藏悬浮面板
     */
    private fun hideFloatPanel() {
        floatPanel?.let {
            try {
                windowManager.removeView(it)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            floatPanel = null
        }
        isPanelShowing = false
    }

    /**
     * 打开主界面
     */
    private fun openMainActivity(navTarget: String? = null) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            navTarget?.let { putExtra("nav_target", it) }
        }
        startActivity(intent)
    }

    /**
     * dp 转 px
     */
    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    /**
     * 悬浮球触摸监听器
     */
    inner class FloatBubbleTouchListener(
        private val layoutParams: WindowManager.LayoutParams
    ) : View.OnTouchListener {

        override fun onTouch(v: View, event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = layoutParams.x
                    initialY = layoutParams.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    return true
                }

                MotionEvent.ACTION_MOVE -> {
                    layoutParams.x = initialX + (event.rawX - initialTouchX).toInt()
                    layoutParams.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(floatBubble, layoutParams)
                    return true
                }

                MotionEvent.ACTION_UP -> {
                    // 边缘吸附
                    val screenWidth = resources.displayMetrics.widthPixels
                    if (layoutParams.x > screenWidth / 2) {
                        layoutParams.x = screenWidth - dpToPx(56)
                    } else {
                        layoutParams.x = 0
                    }
                    windowManager.updateViewLayout(floatBubble, layoutParams)
                    return true
                }
            }
            return false
        }
    }

    companion object {
        const val ACTION_SHOW = "com.lokworld.channel.ACTION_SHOW"
        const val ACTION_HIDE = "com.lokworld.channel.ACTION_HIDE"
        const val ACTION_TOGGLE = "com.lokworld.channel.ACTION_TOGGLE"
        const val ACTION_STOP = "com.lokworld.channel.ACTION_STOP"

        fun show(context: Context) {
            val intent = Intent(context, FloatWindowService::class.java).apply {
                action = ACTION_SHOW
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun hide(context: Context) {
            val intent = Intent(context, FloatWindowService::class.java).apply {
                action = ACTION_HIDE
            }
            context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, FloatWindowService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
