package com.gte.meterreadingceneco.main_feature.presentation.view.fragments.dialogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.FragmentAutoSyncBinding
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.MyPreferences

class AutoSyncFragment : DialogFragment() {

    private lateinit var binding:FragmentAutoSyncBinding
    private lateinit var myPreferences: MyPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_auto_sync, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentAutoSyncBinding.bind(view)
        myPreferences = MyPreferences.getInstance(requireContext())

        val isAllow = myPreferences.getPrefBoolean(ConstantData.ALLOW_AUTO_SYNC)

        if(isAllow) {
            binding.switchButton.isChecked = true
        }

        binding.switchButton.setOnCheckedChangeListener { _, isChecked ->
            myPreferences.savePrefBoolean(ConstantData.ALLOW_AUTO_SYNC, isChecked)
        }
        binding.closeDialog.setOnClickListener {
            dismiss()
        }
    }

    companion object {

        @JvmStatic
        fun newInstance() =
            AutoSyncFragment().apply {}
    }
}