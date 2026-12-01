package com.gte.meterreadingceneco.camerascanner

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.google.zxing.Result
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.core.util.IMeterScanResult
import com.gte.meterreadingceneco.databinding.FragmentScannerBinding
import me.dm7.barcodescanner.zxing.ZXingScannerView

class ScannerFragment : DialogFragment(), ZXingScannerView.ResultHandler {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private lateinit var binding: FragmentScannerBinding
    private lateinit var qrScanActivity: ZXingScannerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(DialogFragment.STYLE_NORMAL, R.style.MyAlertDialogTheme)
        arguments?.let {

        }

        qrScanActivity = ZXingScannerView(requireActivity())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_scanner, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentScannerBinding.bind(view)
        binding.viewScanner.addView(qrScanActivity)
        qrScanActivity.setResultHandler(this) // Register ourselves as a handler for scan results.
        qrScanActivity.startCamera()

        binding.btnClose.setOnClickListener {
            qrScanActivity.stopCamera()
            dismiss()
        }
    }

    override fun onPause() {
        super.onPause()
        qrScanActivity.stopCamera()
    }

    companion object {
        var callback: IMeterScanResult? = null
        @JvmStatic
        fun newInstance() =
            ScannerFragment().apply {
                arguments = Bundle().apply {

                }
            }
    }

    override fun handleResult(data: Result?) {
        callback?.onScanResult(data)
        dismiss()
    }
}