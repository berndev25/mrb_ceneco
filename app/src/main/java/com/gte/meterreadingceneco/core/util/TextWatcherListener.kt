package com.gte.meterreadingceneco.core.util

import android.text.Editable
import android.text.TextWatcher
import com.gte.meterreadingceneco.main_feature.domain.util.ITextListener

class TextWatcherListener constructor(private val callback: ITextListener): TextWatcher {


    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

    }

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        callback.onTextResponse(start)
    }

    override fun afterTextChanged(s: Editable?) {

    }
}