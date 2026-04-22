package com.lokworld.channel.ui.pet

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.lokworld.channel.databinding.FragmentPetListBinding
import com.lokworld.channel.ui.pet.adapter.PetAdapter

/**
 * 宠物列表 Fragment
 */
class PetListFragment : Fragment() {

    private var _binding: FragmentPetListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PetListViewModel by viewModels()
    private lateinit var petAdapter: PetAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPetListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        setupSwipeRefresh()
        setupCompareButton()
        observeViewModel()
        viewModel.loadPets()
    }

    private fun setupRecyclerView() {
        petAdapter = PetAdapter(
            onItemClick = { pet ->
                val intent = Intent(requireContext(), PetDetailActivity::class.java).apply {
                    putExtra("pet_id", pet.id)
                }
                startActivity(intent)
            },
            onItemLongClick = { pet ->
                // 长按进入对比模式
                viewModel.togglePetSelection(pet)
            },
            selectionMode = false,
            onSelectionChanged = null
        )

        binding.petRecyclerView.apply {
            adapter = petAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun setupSearch() {
        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                viewModel.searchPets(s?.toString() ?: "")
            }
        })
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadPets()
        }
    }

    private fun setupCompareButton() {
        binding.compareButton.setOnClickListener {
            val selectedPets = viewModel.getSelectedPets()
            if (selectedPets.size == 2) {
                val intent = Intent(requireContext(), PetCompareActivity::class.java).apply {
                    putExtra("pet1_id", selectedPets[0].id)
                    putExtra("pet2_id", selectedPets[1].id)
                }
                startActivity(intent)
                viewModel.clearSelection()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.pets.observe(viewLifecycleOwner) { pets ->
            petAdapter.submitList(pets)
            binding.emptyView.visibility = if (pets.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.swipeRefresh.isRefreshing = isLoading
        }

        viewModel.selectedPets.observe(viewLifecycleOwner) { selected ->
            binding.compareButton.visibility = if (selected.size == 2) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
