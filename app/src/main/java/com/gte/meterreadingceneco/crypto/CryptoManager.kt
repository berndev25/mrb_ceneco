package com.gte.meterreadingceneco.crypto

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.annotation.RequiresApi
import com.gte.meterreadingceneco.core.util.NativePref
import java.security.KeyStore
import java.security.SecureRandom
import java.util.*
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.M)
class CryptoManager @Inject constructor(){

    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply {
        load(null)
    }

    private val encryptCipher = Cipher.getInstance(TRANSFORMATION).apply {
        init(Cipher.ENCRYPT_MODE,getKey(),IvParameterSpec(NativePref().getNative3().substring(0,16).toByteArray()))
    }

    private fun decryptCipher() = Cipher.getInstance(TRANSFORMATION).apply {
        init(
            Cipher.DECRYPT_MODE,
            getKey(),
            IvParameterSpec(NativePref().getNative3().substring(0,16).toByteArray())
        )
    }
    private fun getKey(): SecretKey {
        return SecretKeySpec(NativePref().getNative3().toByteArray(),ALGORITHM)
    }

    private fun createKey():SecretKey {
        return KeyGenerator.getInstance(ALGORITHM).apply {
            init(
                KeyGenParameterSpec.Builder(
                    "secret",
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(BLOCK_MODE)
                    .setEncryptionPaddings(PADDING)
                    .setUserAuthenticationRequired(false)
                    .setRandomizedEncryptionRequired(true)
                    .build()
            )
        }.generateKey()
    }


    companion object {
        private const val ALGORITHM = KeyProperties.KEY_ALGORITHM_AES
        private const val BLOCK_MODE = KeyProperties.BLOCK_MODE_CBC
        private const val PADDING = KeyProperties.ENCRYPTION_PADDING_PKCS7
        private const val TRANSFORMATION = "$ALGORITHM/$BLOCK_MODE/$PADDING"
    }

    fun encrypt(bytes: ByteArray): String {
        val byte = encryptCipher.doFinal(bytes)
        return encodedToString(byte)
    }

    private fun encodedToString(encrypted: ByteArray) = android.util.Base64.encodeToString(encrypted,android.util.Base64.DEFAULT)
    private fun decodedToByte(encoded:String): ByteArray = android.util.Base64.decode(encoded,android.util.Base64.DEFAULT)
    fun decrypt(encryptedText: String) : String {
        val byte = decodedToByte(encryptedText)
        return decryptCipher().doFinal(byte).decodeToString()
    }
}