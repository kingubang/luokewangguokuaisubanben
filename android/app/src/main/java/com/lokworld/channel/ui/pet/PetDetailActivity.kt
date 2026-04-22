package com.lokworld.channel.ui.pet

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayoutMediator
import com.lokworld.channel.R
import com.lokworld.channel.databinding.ActivityPetDetailBinding

/**
 * 宠物详情页
 */
class PetDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPetDetailBinding
    private val viewModel: PetDetailViewModel by viewModels()

    private val tabTitles = listOf(
        R.string.pet_basic_info,
        R.string.pet_cultivation,
        R.string.pet_capture,
        R.string.pet_advance,
        R.string.pet_variant
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPetDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val petId = intent.getLongExtra("pet_id", 0)
        if (petId == 0L) {
            finish()
            return
        }

        viewModel.loadPetDetail(petId)
        setupToolbar()
        setupViewPager()
        setupFab()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupViewPager() {
        binding.viewPager.adapter = PetDetailPagerAdapter(this)

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = getString(tabTitles[position])
        }.attach()
    }

    private fun setupFab() {
        binding.fabCompare.setOnClickListener {
            // 选择另一只宠物进行对比
            Snackbar.make(binding.root, "请从宠物列表选择另一只宠物", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        viewModel.pet.observe(this) { pet ->
            binding.toolbar.title = pet.name
        }

        viewModel.isLoading.observe(this) { isLoading ->
            // 可以添加加载动画
        }
    }

    /**
     * ViewPager 适配器
     */
    private inner class PetDetailPagerAdapter(activity: AppCompatActivity) :
        FragmentStateAdapter(activity) {

        override fun getItemCount(): Int = tabTitles.size

        override fun createFragment(position: Int): Fragment {
            val petId = intent.getLongExtra("pet_id", 0)
            return when (position) {
                0 -> PetBasicInfoFragment.newInstance(petId)
                1 -> PetCultivationFragment.newInstance(petId)
                2 -> PetCaptureFragment.newInstance(petId)
                3 -> PetAdvanceFragment.newInstance(petId)
                4 -> PetVariantFragment.newInstance(petId)
                else -> PetBasicInfoFragment.newInstance(petId)
            }
        }
    }
}
