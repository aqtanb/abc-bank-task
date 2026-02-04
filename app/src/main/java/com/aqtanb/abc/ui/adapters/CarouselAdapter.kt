package com.aqtanb.abc.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.aqtanb.abc.databinding.ItemCarouselBinding
import com.aqtanb.abc.model.User
import com.aqtanb.abc.utils.loadUrl

class CarouselAdapter(private val users: List<User>) : RecyclerView.Adapter<CarouselAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemCarouselBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val user = users[position]
        holder.binding.carouselImage.loadUrl(user.imageUrl)
    }

    override fun getItemCount(): Int = users.size

    class ViewHolder(val binding: ItemCarouselBinding) : RecyclerView.ViewHolder(binding.root)


}