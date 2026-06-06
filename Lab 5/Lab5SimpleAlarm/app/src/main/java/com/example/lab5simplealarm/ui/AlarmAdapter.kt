package com.example.lab5simplealarm.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5simplealarm.data.AlarmEntity
import com.example.lab5simplealarm.databinding.ItemAlarmBinding
import com.example.lab5simplealarm.utils.TimeUtils

class AlarmAdapter(
    private val onItemClick: (AlarmEntity) -> Unit,
    private val onToggleClick: (AlarmEntity, Boolean) -> Unit
) : ListAdapter<AlarmEntity, AlarmAdapter.AlarmViewHolder>(AlarmDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlarmViewHolder {
        val binding = ItemAlarmBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AlarmViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AlarmViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AlarmViewHolder(private val binding: ItemAlarmBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(alarm: AlarmEntity) {
            binding.tvTime.text = TimeUtils.formatTime(alarm.hour, alarm.minute)
            binding.tvLabel.text = alarm.label.ifEmpty { "A New Alarm!" }
            binding.tvDays.text = TimeUtils.formatDays(alarm.daysMask)
            binding.ivRepeat.visibility = if (alarm.daysMask != 0) View.VISIBLE else View.GONE
            
            // Remove listener before setting state to avoid recursion
            binding.switchEnabled.setOnCheckedChangeListener(null)
            binding.switchEnabled.isChecked = alarm.enabled
            
            binding.switchEnabled.setOnCheckedChangeListener { _, isChecked ->
                onToggleClick(alarm, isChecked)
            }
            
            binding.root.setOnClickListener {
                onItemClick(alarm)
            }
        }
    }

    class AlarmDiffCallback : DiffUtil.ItemCallback<AlarmEntity>() {
        override fun areItemsTheSame(oldItem: AlarmEntity, newItem: AlarmEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AlarmEntity, newItem: AlarmEntity): Boolean {
            return oldItem == newItem
        }
    }
}
