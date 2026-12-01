package com.gte.meterreadingceneco.main_feature.domain.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.io.File

interface IAppResources {
    suspend fun readDatabaseBelowSdk30(context: Activity,fileName: String,file: File): Boolean
    suspend fun readDatabaseSdk30Up(intent: Intent,context: Context): Boolean
    suspend fun getFileName(file: File, context: Context): String
    suspend fun createDirectory(context: Activity,folderName:String): Boolean
    suspend fun exportDatabaseBelowSDK30():Boolean
    suspend fun exportDatabaseSDK30Up(context:Context, uri: Uri):Boolean
}