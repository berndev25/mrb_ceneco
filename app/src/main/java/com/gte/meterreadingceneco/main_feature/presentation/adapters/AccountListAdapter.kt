package com.gte.meterreadingceneco.main_feature.presentation.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.util.IAccountsListener
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import org.w3c.dom.Text

class AccountListAdapter internal constructor(var context: Context) : RecyclerView.Adapter<AccountListAdapter.AccountVH>() {

    private var accounts:List<Account> = emptyList()
    private var callback: IAccountsListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AccountVH {
        return AccountVH(
            LayoutInflater.from(context).inflate(R.layout.account_list_adapter, parent, false)
        )
    }

    override fun onBindViewHolder(holder: AccountVH, position: Int) {
        val data = accounts[position]
        holder.tvAccountId.text = data.AccountID
        holder.tvAccountName.text = data.ConsumerName
        holder.tvMeterSerial.text = data.MeterSerialNo
        holder.tvClassification.text = data.AccountClassification
        holder.tvAddress.text = data.ConnectionAddress
        holder.tvSequenceNo.text = data.SequenceNo
        holder.view.setOnClickListener {
            callback?.onSelectedAccounts(data)
        }

        if(data.ReadingStatus == EnumClass.AccountEnumStatus.ERROR.toString()) {
            holder.lblReasond.visibility = View.VISIBLE
            holder.tvReason.visibility = View.VISIBLE
            holder.tvReason.text = data.Notes4
        }
    }

    override fun getItemCount(): Int {
        return accounts.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setAdapter(accounts:List<Account>, callback: IAccountsListener) {
        this.accounts = accounts
        this.callback = callback
        notifyDataSetChanged()
    }

    class AccountVH(v: View): RecyclerView.ViewHolder(v) {
        val tvAccountName:TextView = v.findViewById(R.id.tv_acc_name)
        val tvAccountId:TextView = v.findViewById(R.id.tv_acc_id)
        val tvMeterSerial:TextView = v.findViewById(R.id.tv_meter_serial)
        val tvClassification:TextView = v.findViewById(R.id.tv_classification)
        val tvAddress:TextView = v.findViewById(R.id.tv_address)
        val tvSequenceNo:TextView = v.findViewById(R.id.tv_sequence_no)
        val lblReasond:TextView = v.findViewById(R.id.reason_label)
        val tvReason: TextView = v.findViewById(R.id.tv_reason)
        val view = v
    }
}