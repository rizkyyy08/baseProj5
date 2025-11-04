package com.pmob.baseproj5

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.pmob.baseproj5.databinding.ItemPostBinding

class BarangAdapter(
    private val onEditClick: (Barang) -> Unit,
    private val onDeleteClick: (Barang) -> Unit
) : ListAdapter<Barang, BarangAdapter.BarangViewHolder>(BarangDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BarangViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BarangViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BarangViewHolder(private val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(barang: Barang) {
            binding.ivPostProfile.load(barang.profilePic) { error(android.R.drawable.ic_menu_gallery) }
            binding.tvPostUsername.text = barang.username
            binding.ivPostImage.load(barang.image) { error(android.R.drawable.ic_menu_gallery) }
            binding.tvPostCaption.text = barang.caption

            binding.ivPostOptions.setOnClickListener { view ->
                val popup = PopupMenu(view.context, view)
                popup.menuInflater.inflate(R.menu.post_options_menu, popup.menu)
                popup.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.menu_edit -> {
                            onEditClick(barang)
                            true
                        }
                        R.id.menu_delete -> {
                            onDeleteClick(barang)
                            true
                        }
                        else -> false
                    }
                }
                popup.show()
            }
        }
    }

    private class BarangDiffCallback : DiffUtil.ItemCallback<Barang>() {
        override fun areItemsTheSame(oldItem: Barang, newItem: Barang): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Barang, newItem: Barang): Boolean {
            return oldItem == newItem
        }
    }
}