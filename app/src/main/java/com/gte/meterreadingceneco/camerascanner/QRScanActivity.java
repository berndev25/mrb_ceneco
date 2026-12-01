package com.gte.meterreadingceneco.camerascanner;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.google.zxing.Result;
import com.gte.meterreadingceneco.core.util.ConstantData;

import me.dm7.barcodescanner.zxing.ZXingScannerView;

public class QRScanActivity extends Activity implements ZXingScannerView.ResultHandler {
    private ZXingScannerView mScannerView;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        mScannerView = new ZXingScannerView(this);   // Programmatically initialize the scanner view
        setContentView(mScannerView);                // Set the scanner view as the content view
        mScannerView.setResultHandler(this); // Register ourselves as a handler for scan results.
        mScannerView.startCamera();          // Start camera on resume
    }

    @Override
    public void onPause() {
        super.onPause();
        mScannerView.stopCamera();           // Stop camera on pause
    }

    @Override
    public void handleResult(Result rawResult) {

        if(!rawResult.getText().trim().isEmpty()) {
            String qrCodeID = rawResult.getText();
            Intent intent = new Intent();
            intent.putExtra(ConstantData.SCAN_RESULT, qrCodeID.trim());
            setResult(Activity.RESULT_OK, intent);
            this.finish();
        }
    }
}
