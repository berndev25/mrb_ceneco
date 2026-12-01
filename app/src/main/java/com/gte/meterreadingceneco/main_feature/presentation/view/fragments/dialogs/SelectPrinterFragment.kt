package com.gte.meterreadingceneco.main_feature.presentation.view.fragments.dialogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.databinding.FragmentSelectPrinterBinding
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.core.util.MyPreferences


class SelectPrinterFragment : DialogFragment() {

    private lateinit var myPreferences: MyPreferences
    private lateinit var binding:FragmentSelectPrinterBinding
    private var radioButton: RadioButton? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {}
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_select_printer, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentSelectPrinterBinding.bind(view)
        myPreferences = MyPreferences.getInstance(requireContext())
        val printerType = myPreferences.getPrefString(ConstantData.PRINTER_TYPE_INTENT)
        printerType?.let {
            if(it == resources.getString(R.string.printer_datamax)) {
                binding.rbDatamax.isEnabled = true
            }else if(it == resources.getString(R.string.printer_wossim)){
                binding.rbWossim.isEnabled = true
            }
        }


        binding.btnSave.setOnClickListener {
            val selectedOption: Int = binding.rdGroup.checkedRadioButtonId
            radioButton = view.findViewById(selectedOption)

            radioButton?.let {
                if(it.text == resources.getString(R.string.printer_datamax)) {
                    myPreferences.savePrefString(ConstantData.PRINTER_TYPE_INTENT, EnumClass.PRINTER_TYPE.DATAMAX.toString())
                }else if(it.text == resources.getString(R.string.printer_wossim)) {
                    myPreferences.savePrefString(ConstantData.PRINTER_TYPE_INTENT, EnumClass.PRINTER_TYPE.WOOSIM.toString())
                }

                dismiss()
            } ?: Toast.makeText(requireContext(),"Select printer to use.",Toast.LENGTH_LONG).show()
        }

        binding.btnCancel.setOnClickListener{
            dismiss()
        }
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            SelectPrinterFragment().apply {
                arguments = Bundle().apply {}
            }
    }
}