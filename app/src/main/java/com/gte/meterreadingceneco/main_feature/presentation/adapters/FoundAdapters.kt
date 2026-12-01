package com.gte.meterreadingceneco.main_feature.presentation.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.DateClass
import com.gte.meterreadingceneco.main_feature.data.local.entity.FoundMetersEntity

class FoundAdapters internal constructor(var context: Context) : RecyclerView.Adapter<FoundAdapters.FoundVH>() {

    private var list:List<FoundMetersEntity> = emptyList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoundVH {
        val itemView = LayoutInflater.from(context).inflate(R.layout.adapter_found_reading_layout,parent,false)
        return FoundVH(itemView)
    }

    override fun onBindViewHolder(holder: FoundVH, position: Int) {
        val data = list[position]
        holder.tvMeterSerial.text = data.meterSerialNo
        holder.tvReading.text = data.kwhUsed
        holder.tvRemarks.text = data.remarks
        holder.tvBrand.text = data.meterBrand

        if(data.uploadStatus == 0) {
            holder.ivIndicator.visibility = View.GONE
        }
        
        val date = DateClass().formatDate(
            ConstantData.DATE_PATTERN_4,
            ConstantData.DATE_PATTERN_3,data.dateRead)
        holder.tvDateRead.text = date
    }

    override fun getItemCount(): Int {
        return list.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setAdapter(list:List<FoundMetersEntity>) {
        this.list = list
        notifyDataSetChanged()
    }

    class FoundVH (itemView: View): RecyclerView.ViewHolder(itemView){
        val tvMeterSerial: TextView = itemView.findViewById(R.id.tv_meter_serial)
        val tvReading: TextView = itemView.findViewById(R.id.tv_reading)
        val tvRemarks: TextView = itemView.findViewById(R.id.tv_remark)
        val tvDateRead: TextView = itemView.findViewById(R.id.tv_date_read)
        val tvBrand:TextView = itemView.findViewById(R.id.tv_meter_brand)
        val ivIndicator:ImageView = itemView.findViewById(R.id.iv_uploaded_indicator)
    }
}