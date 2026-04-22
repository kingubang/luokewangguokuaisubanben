package com.lokworld.channel.ui.pet.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.lokworld.channel.data.model.Pet
import com.lokworld.channel.databinding.ItemPetBinding

class PetAdapter(
    private val onItemClick: (Pet) -> Unit,
    private val onItemLongClick: ((Pet) -> Unit)? = null,
    private val selectionMode: Boolean = false,
    private val onSelectionChanged: ((List<Pet>) -> Unit)? = null
) : ListAdapter<Pet, PetAdapter.ViewHolder>(PetDiffCallback()) {

    private val selectedPets = mutableSetOf<Long>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPetBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun getSelectedPets(): List<Pet> {
        return currentList.filter { selectedPets.contains(it.id) }
    }

    inner class ViewHolder(
        private val binding: ItemPetBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    if (selectionMode) {
                        toggleSelection(getItem(position))
                    } else {
                        onItemClick(getItem(position))
                    }
                }
            }

            binding.root.setOnLongClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemLongClick?.invoke(getItem(position))
                    true
                } else {
                    false
                }
            }

            binding.petCheckbox.setOnCheckedChangeListener { _, isChecked ->
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val pet = getItem(position)
                    if (isChecked) {
                        selectedPets.add(pet.id)
                    } else {
                        selectedPets.remove(pet.id)
                    }
                    onSelectionChanged?.invoke(getSelectedPets())
                }
            }
        }

        private fun toggleSelection(pet: Pet) {
            if (selectedPets.contains(pet.id)) {
                selectedPets.remove(pet.id)
            } else {
                if (selectedPets.size < 2) {
                    selectedPets.add(pet.id)
                }
            }
            binding.petCheckbox.isChecked = selectedPets.contains(pet.id)
            onSelectionChanged?.invoke(getSelectedPets())
        }

        fun bind(pet: Pet) {
            binding.apply {
                petName.text = pet.name
                petQuality.text = pet.getRarityName()
                petLevel.text = "Lv.${pet.level}"

                // 稀有度颜色指示器
                val qualityDrawable = qualityIndicator.background as? GradientDrawable
                    ?: GradientDrawable().also {
                        it.shape = GradientDrawable.OVAL
                        qualityIndicator.background = it
                    }
                qualityDrawable.setColor(pet.getRarityColor())

                // 宠物图片
                Glide.with(petImage)
                    .load(pet.imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .centerCrop()
                    .into(petImage)

                // 选择模式
                if (selectionMode) {
                    petCheckbox.visibility = android.view.View.VISIBLE
                    petCheckbox.isChecked = selectedPets.contains(pet.id)
                } else {
                    petCheckbox.visibility = android.view.View.GONE
                }
            }
        }
    }

    class PetDiffCallback : DiffUtil.ItemCallback<Pet>() {
        override fun areItemsTheSame(oldItem: Pet, newItem: Pet): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Pet, newItem: Pet): Boolean {
            return oldItem == newItem
        }
    }
}
