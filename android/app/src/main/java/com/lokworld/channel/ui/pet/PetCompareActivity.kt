package com.lokworld.channel.ui.pet

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.lokworld.channel.R
import com.lokworld.channel.databinding.ActivityPetCompareBinding

/**
 * 宠物对比页
 */
class PetCompareActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPetCompareBinding
    private val viewModel: PetCompareViewModel by viewModels()
    private lateinit var compareAdapter: CompareResultAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPetCompareBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val pet1Id = intent.getLongExtra("pet1_id", 0)
        val pet2Id = intent.getLongExtra("pet2_id", 0)

        setupToolbar()
        setupRecyclerView()
        setupClickListeners()

        if (pet1Id != 0L && pet2Id != 0L) {
            viewModel.loadCompare(pet1Id, pet2Id)
        }

        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        compareAdapter = CompareResultAdapter()
        binding.compareRecyclerView.apply {
            adapter = compareAdapter
            layoutManager = LinearLayoutManager(this@PetCompareActivity)
        }
    }

    private fun setupClickListeners() {
        binding.pet1Container.setOnClickListener {
            // 选择宠物1
        }

        binding.pet2Container.setOnClickListener {
            // 选择宠物2
        }
    }

    private fun observeViewModel() {
        viewModel.pet1.observe(this) { pet ->
            pet?.let {
                binding.pet1Name.text = it.name
                Glide.with(this)
                    .load(it.imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(binding.pet1Image)
            }
        }

        viewModel.pet2.observe(this) { pet ->
            pet?.let {
                binding.pet2Name.text = it.name
                Glide.with(this)
                    .load(it.imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(binding.pet2Image)
            }
        }

        viewModel.compareResults.observe(this) { results ->
            compareAdapter.submitList(results)
        }
    }
}
