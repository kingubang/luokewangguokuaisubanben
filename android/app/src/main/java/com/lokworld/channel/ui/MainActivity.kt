package com.lokworld.channel.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.snackbar.Snackbar
import com.lokworld.channel.R
import com.lokworld.channel.databinding.ActivityMainBinding
import com.lokworld.channel.service.FloatWindowService

/**
 * 主界面
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (Settings.canDrawOverlays(this)) {
            showFloatWindow()
        } else {
            Snackbar.make(
                binding.root,
                "需要悬浮窗权限才能使用此功能",
                Snackbar.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNavigation()
        setupFloatWindowButton()
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    /**
     * 设置导航
     */
    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNavigation.setupWithNavController(navController)

        // 根据 Intent 导航到指定页面
        val navTarget = intent.getStringExtra("nav_target")
        when (navTarget) {
            "pet" -> navController.navigate(R.id.nav_pet)
            "forum" -> navController.navigate(R.id.nav_forum)
            "chat" -> navController.navigate(R.id.nav_chat)
            "profile" -> navController.navigate(R.id.nav_profile)
        }
    }

    /**
     * 设置悬浮窗按钮
     */
    private fun setupFloatWindowButton() {
        binding.fabFloatWindow.setOnClickListener {
            checkOverlayPermission()
        }
    }

    /**
     * 检查悬浮窗权限
     */
    private fun checkOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                showOverlayPermissionDialog()
            } else {
                showFloatWindow()
            }
        } else {
            showFloatWindow()
        }
    }

    /**
     * 显示悬浮窗权限对话框
     */
    private fun showOverlayPermissionDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.permission_overlay_title)
            .setMessage(R.string.permission_overlay_message)
            .setPositiveButton(R.string.permission_grant) { _, _ ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    overlayPermissionLauncher.launch(intent)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    /**
     * 显示悬浮窗
     */
    private fun showFloatWindow() {
        FloatWindowService.show(this)
        Snackbar.make(
            binding.root,
            R.string.float_window_toast,
            Snackbar.LENGTH_SHORT
        ).show()
    }

    /**
     * 处理 Intent
     */
    private fun handleIntent(intent: Intent?) {
        intent?.getStringExtra("nav_target")?.let { target ->
            when (target) {
                "pet" -> navController.navigate(R.id.nav_pet)
                "forum" -> navController.navigate(R.id.nav_forum)
                "chat" -> navController.navigate(R.id.nav_chat)
                "profile" -> navController.navigate(R.id.nav_profile)
            }
        }
    }
}
