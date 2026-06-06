package com.example.lab5fitnessquest.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5fitnessquest.R
import com.example.lab5fitnessquest.data.AchievementEntity
import com.example.lab5fitnessquest.databinding.ItemBadgeBinding

class BadgeAdapter : RecyclerView.Adapter<BadgeAdapter.BadgeViewHolder>() {

    private var badges = listOf<AchievementEntity>()

    fun submitList(newList: List<AchievementEntity>) {
        badges = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BadgeViewHolder {
        val binding = ItemBadgeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BadgeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BadgeViewHolder, position: Int) {
        holder.bind(badges[position])
    }

    override fun getItemCount(): Int = badges.size

    class BadgeViewHolder(private val binding: ItemBadgeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(badge: AchievementEntity) {
            binding.tvBadgeName.text = badge.name
            if (badge.unlocked) {
                binding.tvBadgeStatus.text = "Unlocked"
                binding.tvBadgeStatus.setTextColor(Color.parseColor("#4CAF50"))
                binding.ivBadgeIcon.imageTintList = null // Original color or highlight
            } else {
                binding.tvBadgeStatus.text = "Locked"
                binding.tvBadgeStatus.setTextColor(Color.parseColor("#9E9E9E"))
            }
        }
    }
}
