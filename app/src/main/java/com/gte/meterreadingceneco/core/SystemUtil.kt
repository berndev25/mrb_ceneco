package com.gte.meterreadingceneco.core

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings.*
import android.util.Log
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import com.google.android.material.snackbar.Snackbar
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.MyPreferences
import java.io.File
import java.io.OutputStream
import java.util.Objects
import javax.inject.Inject
import kotlin.math.ceil

@Suppress("DEPRECATION")
open class SystemUtil @Inject constructor() {
    @SuppressLint("HardwareIds")
    fun getDeviceId(contentResolver: ContentResolver,preferences: MyPreferences):String {
        val myDeviceID = preferences.getPrefString(ConstantData.DEVICE_ID)
        var deviceId = ""
        myDeviceID?.let { d ->
            deviceId = d
            if(d.isEmpty()) {
                deviceId = Secure.getString(contentResolver, Secure.ANDROID_ID)
                preferences.savePrefString(ConstantData.DEVICE_ID,deviceId)
            }
        } ?: kotlin.run {
            deviceId = Secure.getString(contentResolver, Secure.ANDROID_ID)
            preferences.savePrefString(ConstantData.DEVICE_ID,deviceId)
        }

        return deviceId
    }

    open fun takePhoto(resolver: ContentResolver,result: ActivityResult?,context: Context,fileName: String, folderName: String): Boolean {
        //var bitmap: Bitmap? = null
        var isSave = false
        if (result != null) {
            if(Activity.RESULT_OK == result.resultCode) {
                val b = result.data!!.extras!!.get("data") as Bitmap
                isSave = saveImage(resolver, b,fileName,folderName)
                //bitmap = Bitmap.createScaledBitmap(b, 200, 200, true)
            }
        }else{
            Toast.makeText(context,"Camera result is null",Toast.LENGTH_LONG).show()
        }

        return isSave
    }

    private fun saveImage(resolver: ContentResolver, bitmap: Bitmap, fileName: String, folderName: String): Boolean {
        val cv = ContentValues()
        cv.put(MediaStore.MediaColumns.DISPLAY_NAME,fileName)
        cv.put(MediaStore.MediaColumns.MIME_TYPE,"image/jpg")
        cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES+ File.separator+folderName)
        val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,cv)
        val fos = resolver.openOutputStream(Objects.requireNonNull(imageUri)!!)!!
        bitmap.compress(Bitmap.CompressFormat.JPEG,100,fos)

        Objects.requireNonNull(fos)
        val cursor = resolver.query(imageUri!!,null,null,null,null)
        if(cursor != null) {
            cursor.moveToFirst()
            val idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA)
            cursor.getString(idx)
            cursor.close()
            return true
        }
        return false
    }

    fun openFolder(fileName: String,activityResultPictureIntent: ActivityResultLauncher<Intent>) {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/jpg"
            putExtra(Intent.EXTRA_TITLE, fileName)
        }

        activityResultPictureIntent.launch(Intent.createChooser(intent, "Select folder, use sd card"))
    }

    fun writeOutputImage(result: ActivityResult?,contentResolver: ContentResolver,bitmap: Bitmap) {

        if (result != null) {
            if(Activity.RESULT_OK == result.resultCode) {
                result.data?.data?.also { uri ->
                    try {
                        val outputStream = contentResolver.openOutputStream(uri)
                        outputStream?.let {
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
                            outputStream.close()
                        }
                    }catch (e: NullPointerException){
                        Log.e("MRB","exception: ${e.message}")
                    }
                }
            }
        }
    }
    private fun shrinkBitmap(file: String?, width: Int, height: Int): Bitmap {
        val bmpFactoryOptions = BitmapFactory.Options()
        //bmpFactoryOptions.inJustDecodeBounds = true
        val heightRatio = ceil(bmpFactoryOptions.outHeight / height.toFloat()).toInt()
        val widthRatio = ceil(bmpFactoryOptions.outWidth / width.toFloat()).toInt()
        if (heightRatio > 1 || widthRatio > 1) {
            if (heightRatio > widthRatio) {
                bmpFactoryOptions.inSampleSize = heightRatio
            } else {
                bmpFactoryOptions.inSampleSize = widthRatio
            }
        }
        bmpFactoryOptions.inJustDecodeBounds = false
        return BitmapFactory.decodeFile(file, bmpFactoryOptions)
    }

    fun appAlertDialog(){

    }
}