package com.aqtanb.abc.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.aqtanb.abc.databinding.ItemListBinding
import com.aqtanb.abc.model.User
import com.aqtanb.abc.utils.loadUrl

class ListAdapter(private var users: List<User>): RecyclerView.Adapter<ListAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val user = users[position]
        holder.binding.listItemName.text = user.fullName
        holder.binding.listItemEmail.text = user.email
        holder.binding.listItemImage.loadUrl(user.imageUrl)
    }

    override fun getItemCount(): Int = users.size

    fun updateList(newUsers: List<User>) {
        val diffCallback = object : DiffUtil.Callback() {
            override fun getOldListSize() = users.size
            override fun getNewListSize() = newUsers.size
            override fun areItemsTheSame(oldIndex: Int, newIndex: Int) = users[oldIndex].email == newUsers[newIndex].email
            override fun areContentsTheSame(oldIndex: Int, newIndex: Int) = users[oldIndex] == newUsers[newIndex]
        }
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        users = newUsers
        diffResult.dispatchUpdatesTo(this)
    }

    class ViewHolder(val binding: ItemListBinding) : RecyclerView.ViewHolder(binding.root)
}