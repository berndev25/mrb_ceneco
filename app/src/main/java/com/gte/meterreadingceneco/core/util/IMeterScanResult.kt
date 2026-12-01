package com.gte.meterreadingceneco.core.util

import com.google.zxing.Result

interface IMeterScanResult {
    fun onScanResult(data: Result?)
}