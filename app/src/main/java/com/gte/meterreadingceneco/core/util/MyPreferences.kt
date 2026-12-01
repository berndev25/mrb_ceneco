package com.gte.meterreadingceneco.core.util

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject


@Module
@InstallIn(SingletonComponent::class)
class MyPreferences @Inject constructor(context: Context) {
    private val sharedPreferences: SharedPreferences? =
        context.getSharedPreferences("MyPref", MODE_PRIVATE)

    fun savePrefString(key: String, value: String) {
        val prefsEditor = sharedPreferences!!.edit()
        prefsEditor.putString(key, value)
        prefsEditor.apply()
    }

    fun savePrefBoolean(key: String, value: Boolean) {
        val prefsEditor = sharedPreferences!!.edit()
        prefsEditor.putBoolean(key, value)
        prefsEditor.apply()
    }

    fun savePrefInt(key: String, value: Int) {
        val prefsEditor = sharedPreferences!!.edit()
        prefsEditor.putInt(key, value)
        prefsEditor.apply()
    }

    fun getPrefString(key: String): String? {
        return if (sharedPreferences != null) {
            sharedPreferences.getString(key, "")
        } else ""
    }

    fun getPrefBoolean(key: String): Boolean {
        return sharedPreferences?.getBoolean(key, false) ?: false
    }

    fun getPrefInt(key: String): Int {
        return sharedPreferences?.getInt(key, 0) ?: 0
    }

    fun clear(){
        val editor: SharedPreferences.Editor = sharedPreferences!!.edit()
        editor.clear()
        editor.apply()
    }

    companion object {

        private var preference: MyPreferences? = null


        fun getInstance(context: Context): MyPreferences {
            if (preference == null) {
                preference = MyPreferences(context)
            }

            return preference as MyPreferences
        }
    }


}