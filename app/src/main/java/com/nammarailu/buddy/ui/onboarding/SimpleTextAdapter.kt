package com.nammarailu.buddy.ui.onboarding

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nammarailu.buddy.databinding.ItemSelectableRowBinding

/** Generic selectable row adapter used across all onboarding steps. */
class SimpleTextAdapter<T : Any>(
    private val title: (T) -> String,
    private val subtitle: (T) -> String? = { null },
    private val onClick: (T) -> Unit
) : ListAdapter<T, SimpleTextAdapter.VH>(
    object : DiffUtil.ItemCallback<T>() {
        override fun areItemsTheSame(a: T, b: T) = a == b
        override fun areContentsTheSame(a: T, b: T) = a == b
    }
) {
    class VH(val b: ItemSelectableRowBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemSelectableRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.b.tvTitle.text = title(item)
        val sub = subtitle(item)
        holder.b.tvSubtitle.text = sub
        holder.b.tvSubtitle.visibility = if (sub.isNullOrBlank()) android.view.View.GONE else android.view.View.VISIBLE
        holder.b.root.setOnClickListener { onClick(item) }
    }
}
