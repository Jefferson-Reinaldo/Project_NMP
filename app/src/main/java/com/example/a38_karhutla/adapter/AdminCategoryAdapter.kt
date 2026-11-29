package com.example.a38_karhutla.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.a38_karhutla.R
import com.example.a38_karhutla.databinding.ItemCategoryAdminBinding
import com.example.a38_karhutla.model.Category
import com.squareup.picasso.Picasso

class AdminCategoryAdapter(
    private val categories: ArrayList<Category>,
    private val onDeleteClick: (Category) -> Unit
) : RecyclerView.Adapter<AdminCategoryAdapter.AdminCategoryViewHolder>() {

    class AdminCategoryViewHolder(val binding: ItemCategoryAdminBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminCategoryViewHolder {
        val binding = ItemCategoryAdminBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AdminCategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdminCategoryViewHolder, position: Int) {
        val category = categories[position]
        holder.binding.txtAdminCategoryName.text = category.name
        holder.binding.txtAdminCategoryDesc.text =
            if (category.description.isNotEmpty()) category.description else "-"

        if (category.iconUrl.isNotEmpty()) {
            Picasso.get()
                .load(category.iconUrl)
                .placeholder(R.drawable.ic_exam_logo)
                .error(R.drawable.ic_exam_logo)
                .into(holder.binding.imgAdminCategoryIcon)
        } else {
            holder.binding.imgAdminCategoryIcon.setImageResource(R.drawable.ic_exam_logo)
        }

        holder.binding.btnDeleteCategory.setOnClickListener {
            onDeleteClick(category)
        }
    }

    override fun getItemCount(): Int = categories.size
}
