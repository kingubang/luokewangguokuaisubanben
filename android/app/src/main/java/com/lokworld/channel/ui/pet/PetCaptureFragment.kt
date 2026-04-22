package com.lokworld.channel.ui.pet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.lokworld.channel.databinding.FragmentPetCaptureBinding

class PetCaptureFragment : Fragment() {
    private var _binding: FragmentPetCaptureBinding? = null
    private val binding get() = _binding!!
    private var petId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        petId = arguments?.getLong("pet_id") ?: 0
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPetCaptureBinding.inflate(inflater, container, false)
        return binding.root
    }

    fun updateCaptureInfo(info: String?) {
        binding.captureInfo.text = info ?: "暂无捕获信息"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(petId: Long) = PetCaptureFragment().apply {
            arguments = Bundle().apply { putLong("pet_id", petId) }
        }
    }
}
