package com.lokworld.channel.ui.pet

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.lokworld.channel.R
import com.lokworld.channel.data.model.PetCompareResult
import com.lokworld.channel.databinding.ItemCompareResultBinding

class CompareResultAdapter : ListAdapter<PetCompareResult, CompareResultAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCompareResultBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemCompareResultBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(result: PetCompareResult) {
            binding.apply {
                attributeName.text = result.attribute
                attributeValue.text = result.value

                // 高亮显示更好的属性
                if (result.isBetter) {
                    attributeValue.setTextColor(
                        ContextCompat.getColor(root.context, R.color.success)
                    )
                } else {
                    attributeValue.setTextColor(
                        ContextCompat.getColor(root.context, R.color.text_secondary)
                    )
                }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<PetCompareResult>() {
        override fun areItemsTheSame(oldItem: PetCompareResult, newItem: PetCompareResult): Boolean {
            return oldItem.pet.id == newItem.pet.id && oldItem.attribute == newItem.attribute
        }

        override fun areContentsTheSame(oldItem: PetCompareResult, newItem: PetCompareResult): Boolean {
            return oldItem == newItem
        }
    }
}
