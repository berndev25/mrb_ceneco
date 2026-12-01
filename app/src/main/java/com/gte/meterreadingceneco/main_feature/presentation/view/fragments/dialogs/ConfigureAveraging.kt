package com.gte.meterreadingceneco.main_feature.presentation.view.fragments.dialogs

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.fragment.app.DialogFragment
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.ConfigureAverageReadingBinding
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.MyPreferences

class ConfigureAveraging: DialogFragment() {

    private lateinit var binding:ConfigureAverageReadingBinding
    private lateinit var myPreferences: MyPreferences
    companion object {
        fun newInstance(): ConfigureAveraging {
            return ConfigureAveraging()
        }
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.configure_average_reading,container)
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = ConfigureAverageReadingBinding.bind(view)
        myPreferences = MyPreferences.getInstance(requireContext())

        val isAllow = myPreferences.getPrefBoolean(ConstantData.ALLOW_AVERAGING)
        if(isAllow) {
            binding.switchButton.isChecked = true
        }

        binding.switchButton.setOnCheckedChangeListener { _, isChecked ->
            myPreferences.savePrefBoolean(ConstantData.ALLOW_AVERAGING, isChecked)
        }

        binding.closeDialog.setOnClickListener {
            dismiss()
        }
    }
}
