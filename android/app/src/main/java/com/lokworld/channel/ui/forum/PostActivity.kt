package com.lokworld.channel.ui.forum

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.lokworld.channel.data.remote.TokenManager
import com.lokworld.channel.databinding.ActivityPostBinding
import kotlinx.coroutines.launch

/**
 * 发帖页
 */
class PostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPostBinding
    private val viewModel: PostViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPostBinding.inflate(layoutInflater)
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
        binding.publishButton.setOnClickListener {
            val title = binding.postTitleInput.text?.toString()?.trim()
            val content = binding.postContentInput.text?.toString()?.trim()

            when {
                title.isNullOrEmpty() -> {
                    Toast.makeText(this, "请输入标题", Toast.LENGTH_SHORT).show()
                }
                content.isNullOrEmpty() -> {
                    Toast.makeText(this, "请输入内容", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    viewModel.createPost(title, content)
                }
            }
        }
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.publishButton.isEnabled = !isLoading
        }

        viewModel.postCreated.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "发布成功", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
