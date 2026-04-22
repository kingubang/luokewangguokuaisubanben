package com.lokworld.channel.ui.forum

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.lokworld.channel.R
import com.lokworld.channel.data.remote.TokenManager
import com.lokworld.channel.databinding.ActivityProfileBinding
import com.lokworld.channel.ui.chat.MessageListActivity

/**
 * 个人中心页
 */
class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupListeners()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupListeners() {
        binding.btnTeamSelector.setOnClickListener {
            // 打开阵容选择器
        }

        binding.btnMessageList.setOnClickListener {
            startActivity(Intent(this, MessageListActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            viewModel.logout()
            finish()
        }
    }

    private fun observeViewModel() {
        viewModel.user.observe(this) { user ->
            user?.let {
                binding.profileName.text = it.nickname ?: it.username
                binding.vipBadge.visibility = if (it.isVip) View.VISIBLE else View.GONE

                Glide.with(this)
                    .load(it.avatar)
                    .placeholder(android.R.drawable.ic_menu_myplaces)
                    .circleCrop()
                    .into(binding.profileAvatar)

                binding.postCount.text = it.postCount.toString()
                binding.followCount.text = it.followCount.toString()
                binding.fansCount.text = it.fansCount.toString()
            }
        }

        viewModel.isLoggedIn.observe(this) { isLoggedIn ->
            if (!isLoggedIn) {
                // 跳转登录
                finish()
            }
        }
    }
}
