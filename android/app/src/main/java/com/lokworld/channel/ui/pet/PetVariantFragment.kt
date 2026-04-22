package com.lokworld.channel.ui.pet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.lokworld.channel.databinding.FragmentPetVariantBinding

class PetVariantFragment : Fragment() {
    private var _binding: FragmentPetVariantBinding? = null
    private val binding get() = _binding!!
    private var petId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        petId = arguments?.getLong("pet_id") ?: 0
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPetVariantBinding.inflate(inflater, container, false)
        return binding.root
    }

    fun updateVariantInfo(info: String?) {
        binding.variantInfo.text = info ?: "暂无异色信息"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(petId: Long) = PetVariantFragment().apply {
            arguments = Bundle().apply { putLong("pet_id", petId) }
        }
    }
}
