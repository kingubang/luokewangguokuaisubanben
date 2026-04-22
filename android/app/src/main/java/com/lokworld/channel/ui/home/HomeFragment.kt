package com.lokworld.channel.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.lokworld.channel.R
import com.lokworld.channel.databinding.FragmentHomeBinding
import com.lokworld.channel.ui.chat.WorldChatActivity
import com.lokworld.channel.ui.forum.PostDetailActivity
import com.lokworld.channel.ui.pet.PetDetailActivity

/**
 * 首页 Fragment
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var recentPostsAdapter: RecentPostsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
        viewModel.loadData()
    }

    private fun setupRecyclerView() {
        recentPostsAdapter = RecentPostsAdapter { post ->
            val intent = Intent(requireContext(), PostDetailActivity::class.java).apply {
                putExtra("post_id", post.id)
            }
            startActivity(intent)
        }

        binding.recentPostsRecycler.apply {
            adapter = recentPostsAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun setupClickListeners() {
        binding.cardPet.setOnClickListener {
            findNavController().navigate(R.id.nav_pet)
        }

        binding.cardForum.setOnClickListener {
            findNavController().navigate(R.id.nav_forum)
        }

        binding.cardChat.setOnClickListener {
            startActivity(Intent(requireContext(), WorldChatActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.recentPosts.observe(viewLifecycleOwner) { posts ->
            recentPostsAdapter.submitList(posts.take(5))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
