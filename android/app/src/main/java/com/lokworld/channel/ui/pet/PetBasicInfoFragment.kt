package com.lokworld.channel.ui.pet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.lokworld.channel.R
import com.lokworld.channel.databinding.FragmentPetBasicInfoBinding

/**
 * 宠物基础信息 Fragment
 */
class PetBasicInfoFragment : Fragment() {

    private var _binding: FragmentPetBasicInfoBinding? = null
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
        _binding = FragmentPetBasicInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // 基础信息会在 ViewModel 中加载后更新
    }

    fun updatePetInfo(pet: com.lokworld.channel.data.model.Pet) {
        binding.apply {
            Glide.with(this@PetBasicInfoFragment)
                .load(pet.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(petImage)

            petName.text = pet.name
            petQuality.text = pet.getRarityName()
            petElement.text = "元素: ${pet.elementType}"
            petLevel.text = "等级: ${pet.level}"
            petGrowthRate.text = "成长率: ${pet.growthRate}"
            petDescription.text = pet.description ?: "暂无描述"

            // 资质信息
            hpValue.text = "${pet.hp}"
            attackValue.text = "${pet.attack}"
            defenseValue.text = "${pet.defense}"
            speedValue.text = "${pet.speed}"

            // 稀有度背景色
            qualityIndicator.setBackgroundColor(pet.getRarityColor())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(petId: Long) = PetBasicInfoFragment().apply {
            arguments = Bundle().apply {
                putLong("pet_id", petId)
            }
        }
    }
}
