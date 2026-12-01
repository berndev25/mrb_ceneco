package com.gte.meterreadingceneco.main_feature.domain.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import com.gte.meterreadingceneco.BackupData
import java.io.*
import java.lang.Exception
import javax.inject.Inject

class AppResources @Inject constructor() : IAppResources {

    override suspend fun readDatabaseBelowSdk30(
        context: Activity,
        fileName: String,
        file: File
    ): Boolean {
        var readSuccess = false

        if (!fileName.equals(
                "",
                ignoreCase = true
            ) && fileName.contains("mrbceneco.db")
        ) {
            val backUpData = BackupData()
            readSuccess = backUpData.readDatabase(fileName, file)
        }

        return readSuccess
    }

    override suspend fun getFileName(file: File, context: Context): String {
        var fname = ""
        try {
            val list = file.listFiles()
            if (list != null) {
                for (f in list) {
                    fname = f.name
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return fname
    }

    override suspend fun createDirectory(context: Activity, folderName: String): Boolean {
        var create = false
        try {
            val fileRoot = Environment.getExternalStorageDirectory()
            val dir = File(fileRoot.absolutePath + "/$folderName")
            create = if (!dir.exists()) {
                dir.mkdirs()
            } else {
                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return create
    }

    override suspend fun readDatabaseSdk30Up(intent: Intent, context: Context): Boolean {
        val uri = intent.data
        val backUpData = BackupData()
        uri?.let { u ->
            return backUpData.readDatabaseSDK30Above(u,context)
        } ?: kotlin.run {
            return false
        }
    }

    override suspend fun exportDatabaseBelowSDK30(): Boolean {
        val backupData = BackupData()
        return backupData.exportDatabaseBelowSDK30()
    }

    override suspend fun exportDatabaseSDK30Up(context: Context, uri: Uri): Boolean {
        val backupData = BackupData()
        return backupData.exportDatabaseSDK30Up(context, uri)
    }
}