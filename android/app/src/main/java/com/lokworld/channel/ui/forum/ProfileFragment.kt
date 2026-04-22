package com.lokworld.channel.ui.forum

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.lokworld.channel.data.remote.TokenManager
import com.lokworld.channel.databinding.FragmentProfileBinding
import com.lokworld.channel.ui.chat.MessageListActivity

/**
 * 个人中心 Fragment
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnTeamSelector.setOnClickListener {
            // 打开阵容选择器
        }

        binding.btnMessageList.setOnClickListener {
            startActivity(Intent(requireContext(), MessageListActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            viewModel.logout()
        }

        binding.btnLoginWechat.setOnClickListener {
            // 微信登录
        }

        binding.btnLoginQq.setOnClickListener {
            // QQ登录
        }
    }

    private fun observeViewModel() {
        viewModel.isLoggedIn.observe(viewLifecycleOwner) { isLoggedIn ->
            if (isLoggedIn) {
                binding.loggedInLayout.visibility = View.VISIBLE
                binding.loggedOutLayout.visibility = View.GONE
            } else {
                binding.loggedInLayout.visibility = View.GONE
                binding.loggedOutLayout.visibility = View.VISIBLE
            }
        }

        viewModel.user.observe(viewLifecycleOwner) { user ->
            user?.let {
                binding.profileName.text = it.nickname ?: it.username
                binding.vipBadge.visibility = if (it.isVip) View.VISIBLE else View.GONE

                Glide.with(this)
                    .load(it.avatar)
                    .placeholder(android.R.drawable.ic_menu_myplaces)
                    .circleCrop()
                    .into(binding.profileAvatar)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
