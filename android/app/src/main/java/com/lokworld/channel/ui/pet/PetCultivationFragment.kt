package com.lokworld.channel.ui.pet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.lokworld.channel.databinding.FragmentPetCultivationBinding

/**
 * 宠物培养建议 Fragment
 */
class PetCultivationFragment : Fragment() {

    private var _binding: FragmentPetCultivationBinding? = null
    private val binding get() = _binding!!

    private var petId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        petId = arguments?.getLong("pet_id") ?: 0
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPetCultivationBinding.inflate(inflater, container, false)
        return binding.root
    }

    fun updateCultivationTips(tips: String?) {
        binding.cultivationTips.text = tips ?: "暂无培养建议"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(petId: Long) = PetCultivationFragment().apply {
            arguments = Bundle().apply {
                putLong("pet_id", petId)
            }
        }
    }
}
