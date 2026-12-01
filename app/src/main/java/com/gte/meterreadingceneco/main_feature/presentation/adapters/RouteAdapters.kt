package com.gte.meterreadingceneco.main_feature.presentation.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.main_feature.domain.util.IRouteListener
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes

class RouteAdapters internal constructor(var context: Context) : RecyclerView.Adapter<RouteAdapters.PendingVH>(){
    private var list = emptyList<Routes>()
    var listener: IRouteListener? = null
    var accountStatus:String = ""
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PendingVH {
        val itemView = LayoutInflater.from(context).inflate(R.layout.pending_adapter_layout,parent,false)
        return PendingVH(itemView)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: PendingVH, position: Int) {
        val reader = list[position]
        holder.tvDistrict.text = reader.TownCode
        holder.tvRouteNo.text = reader.RouteCode
        holder.tvAccountStatus.text = accountStatus
        holder.tvRouteName.text = reader.RouteNameAndZone
        holder.itemView.setOnClickListener {
            listener!!.onListener(reader)
        }
    }


    inner class PendingVH(itemView: View): RecyclerView.ViewHolder(itemView){
        val tvDistrict: TextView = itemView.findViewById(R.id.tv_district_no)
        val tvRouteNo: TextView = itemView.findViewById(R.id.tv_route_no)
        val tvAccountStatus:TextView = itemView.findViewById(R.id.tv_acc_status)
        val tvRouteName:TextView = itemView.findViewById(R.id.tv_route_desc)
    }

    @SuppressLint("NotifyDataSetChanged")
    internal fun setRoute(list:List<Routes>, accountStatus:String, listener: IRouteListener){
        this.list = list
        this.listener = listener
        this.accountStatus = accountStatus
        notifyDataSetChanged()
    }
}