package com.gte.meterreadingceneco

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log
import com.gte.meterreadingceneco.core.util.DateToday
import java.io.*
import java.nio.channels.FileChannel

open class BackupData {
    //this only for sdk below 30
    fun readDatabase(fileName: String, file: File):Boolean{
        val state: String = Environment.getExternalStorageState()
        return if (Environment.MEDIA_MOUNTED == state) {
            val sqliteDir = Environment.getDataDirectory()
            val currentDBPath = "/data/com.gte.meterreadingceneco/databases/mrbceneco.db"
            val dtnDB = File(sqliteDir, currentDBPath)
            val exportedDB = File(file, fileName)
            try {
                val source = FileInputStream(exportedDB).channel
                val destination = FileOutputStream(dtnDB).channel
                destination.transferFrom(source, 0, source.size())
                source.close()
                destination.close()
                exportedDB.delete()
                true
            } catch (e: FileNotFoundException) {
                e.printStackTrace()
                false
            } catch (e: IOException) {
                e.printStackTrace()
                false
            }
        } else {
            false
        }
    }

    fun readDatabaseSDK30Above(uri: Uri, context: Context):Boolean{
        var isSuccess = false
        try {
            Log.e("MRB","uri: $uri")
            val dbFile: File = context.getDatabasePath("mrbceneco.db")
            Log.e("MRB","dbFile: $dbFile")
            val fis: InputStream? = context.contentResolver.openInputStream(uri)
            val fos = FileOutputStream(dbFile)
            val buffer = ByteArray(1024)
            var length: Int
            fis?.let { ist ->
                while (ist.read(buffer).also {
                        length = it
                    } > 0) {
                    fos.write(buffer, 0, length)
                }

                // Close the streams
                fos.flush()
                fos.close()
                ist.close()
                isSuccess = true
            }
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
            Log.e("WriteDB","error: ${e.message}")
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e("WriteDB","IOException: ${e.message}")
        } catch (e: Exception) {
            Log.e("WriteDB","Exception: ${e.message}")
        }
        return isSuccess
    }

    fun exportDatabaseBelowSDK30():Boolean{
        val state: String = Environment.getExternalStorageState()
        if (Environment.MEDIA_MOUNTED == state) {
            val sqliteDir: File = Environment.getDataDirectory()
            val root: File = Environment.getExternalStorageDirectory()
            val dir = File(root.absolutePath.toString() + "/Documents")
            if (!dir.exists()) {
                dir.mkdir()
            }
            val currentDBPath =
                "/data/" + "com.gte.meterreadingceneco/databases/mrbceneco.db"
            val backupDB =
                File(dir, "mrbceneco.db-" + DateToday().getDate())
            val currentDB = File(sqliteDir, currentDBPath)
            try {
                val source: FileChannel = FileInputStream(currentDB).channel
                val destination: FileChannel = FileOutputStream(backupDB).channel
                destination.transferFrom(source, 0, source.size())
                source.close()
                destination.close()
                return true
            } catch (e: FileNotFoundException) {
                e.printStackTrace()
                Log.e("ExportDBBelowSDK30", "FileNotFoundException: ${e.message}")
            } catch (e: IOException) {
                e.printStackTrace()
                Log.e("ExportDBBelowSDK30", "IOException: ${e.message}")
            }
        }

        return false
    }

    @SuppressLint("Recycle")
    fun exportDatabaseSDK30Up(context:Context, uri: Uri):Boolean{
        try {
            val  outputStream = context.contentResolver.openOutputStream(uri)
            outputStream?.let { os ->
                //val dbFile: File = context.getDatabasePath("mrbceneco.db")
                val dbFile = File("data/data/com.gte.meterreadingceneco/databases/mrbceneco.db")
                val fis = FileInputStream(dbFile)
                val buffer = ByteArray(1024)
                var length: Int
                while (fis.read(buffer).also { length = it } > 0) {
                    os.write(buffer, 0, length)
                }
                os.flush()
                os.close()
                fis.close()
                return true
            }
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
            Log.e("ExportDBSDK30Up", "FileNotFoundException: ${e.message}")
        }catch (e: Exception) {
            Log.e("ExportDBSDK30Up", "IOException: ${e.message}")
        }
        return false
    }
}