package com.lokworld.channel.ui.forum

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.lokworld.channel.R
import com.lokworld.channel.databinding.ActivityPostDetailBinding
import com.lokworld.channel.ui.forum.adapter.CommentAdapter

/**
 * 帖子详情页
 */
class PostDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPostDetailBinding
    private val viewModel: PostViewModel by viewModels()
    private lateinit var commentAdapter: CommentAdapter

    private var postId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPostDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        postId = intent.getLongExtra("post_id", 0)
        if (postId == 0L) {
            finish()
            return
        }

        setupToolbar()
        setupRecyclerView()
        setupListeners()
        observeViewModel()

        viewModel.loadPostDetail(postId)
        viewModel.loadComments(postId)
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        commentAdapter = CommentAdapter()
        binding.commentsRecycler.apply {
            adapter = commentAdapter
            layoutManager = LinearLayoutManager(this@PostDetailActivity)
        }
    }

    private fun setupListeners() {
        binding.sendCommentButton.setOnClickListener {
            val content = binding.commentInput.text?.toString()?.trim()
            if (!content.isNullOrEmpty()) {
                viewModel.addComment(postId, content)
                binding.commentInput.text?.clear()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.post.observe(this) { post ->
            post?.let {
                binding.toolbar.title = it.title
            }
        }

        viewModel.comments.observe(this) { comments ->
            commentAdapter.submitList(comments)
        }
    }
}
