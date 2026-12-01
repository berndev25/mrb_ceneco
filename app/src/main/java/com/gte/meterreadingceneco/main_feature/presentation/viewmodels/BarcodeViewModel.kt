package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.gte.meterreadingceneco.main_feature.presentation.data_model.BarcodeModel


class BarcodeViewModel(model: BarcodeModel): ViewModel() {
    var Barcode = model.barcode
}