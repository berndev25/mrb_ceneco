package com.gte.meterreadingceneco.main_feature.presentation.util

import android.view.View
import android.widget.TextView
import com.gte.meterreadingceneco.BuildConfig
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import javax.inject.Inject

interface IMainHelperClass {
    fun setReaderDetail(header: View, route: Routes?)
}


class MainClassHelper @Inject constructor(): IMainHelperClass {
    override fun setReaderDetail(header: View, route: Routes?) {
        val tvHeader: TextView = header.findViewById(R.id.header_image)
        val tvHeaderName: TextView = header.findViewById(R.id.tv_reader_name)
        val tvHeaderID: TextView = header.findViewById(R.id.tv_reader_id)
        val tvHeaderAppVersion: TextView = header.findViewById(R.id.tv_app_version)
        route?.let {
            val first = it.ReaderName.substring(0,1)
            tvHeader.text = first.uppercase()
            tvHeaderName.text = it.ReaderName
            tvHeaderID.text = it.ReaderID
        } ?: kotlin.run {
            tvHeader.text = "?"
            tvHeaderName.text = ""
            tvHeaderID.text = ""
        }

        val version = BuildConfig.VERSION_NAME.split(" ").toTypedArray()
        val txt = "App Version: " + version[0]
        tvHeaderAppVersion.text = txt
    }
}