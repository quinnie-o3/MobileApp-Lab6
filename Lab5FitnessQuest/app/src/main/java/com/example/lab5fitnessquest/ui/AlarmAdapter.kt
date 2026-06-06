package com.example.lab5fitnessquest.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5fitnessquest.data.AlarmEntity
import com.example.lab5fitnessquest.databinding.ItemAlarmBinding
import java.util.Locale

class AlarmAdapter(
    private val onToggle: (AlarmEntity, Boolean) -> Unit,
    private val onDelete: (AlarmEntity) -> Unit
) : RecyclerView.Adapter<AlarmAdapter.AlarmViewHolder>() {

    private var alarms = listOf<AlarmEntity>()

    fun submitList(newList: List<AlarmEntity>) {
        alarms = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlarmViewHolder {
        val binding = ItemAlarmBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AlarmViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AlarmViewHolder, position: Int) {
        holder.bind(alarms[position])
    }

    override fun getItemCount(): Int = alarms.size

    inner class AlarmViewHolder(private val binding: ItemAlarmBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(alarm: AlarmEntity) {
            binding.tvAlarmTime.text = String.format(Locale.getDefault(), "%02d:%02d", alarm.hour, alarm.minute)
            binding.tvAlarmLabel.text = alarm.label
            binding.tvAlarmDays.text = getDaysText(alarm.daysMask)
            
            binding.switchAlarm.setOnCheckedChangeListener(null)
            binding.switchAlarm.isChecked = alarm.enabled
            binding.switchAlarm.setOnCheckedChangeListener { _, isChecked ->
                onToggle(alarm, isChecked)
            }

            binding.btnDeleteAlarm.setOnClickListener {
                onDelete(alarm)
            }
        }

        private fun getDaysText(mask: Int): String {
            if (mask == 0) return "Once"
            if (mask == 127) return "Every day"
            val days = mutableListOf<String>()
            if (mask and 1 != 0) days.add("Mon")
            if (mask and 2 != 0) days.add("Tue")
            if (mask and 4 != 0) days.add("Wed")
            if (mask and 8 != 0) days.add("Thu")
            if (mask and 16 != 0) days.add("Fri")
            if (mask and 32 != 0) days.add("Sat")
            if (mask and 64 != 0) days.add("Sun")
            return days.joinToString(", ")
        }
    }
}
