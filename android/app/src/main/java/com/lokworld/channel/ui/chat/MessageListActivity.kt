package com.lokworld.channel.ui.chat

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.lokworld.channel.databinding.ActivityMessageListBinding

/**
 * 消息列表页
 */
class MessageListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMessageListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMessageListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
}
