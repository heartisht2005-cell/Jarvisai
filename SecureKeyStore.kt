package com.jarvis.ai
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecureKeyStore(context: Context) {
 private val prefs = context.getSharedPreferences("jarvis_private", Context.MODE_PRIVATE)
 private val alias = "jarvis_api_key_aes"
 fun save(value: String) {
  if (value.isBlank()) { prefs.edit().remove("data").remove("iv").apply(); return }
  val c = Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.ENCRYPT_MODE, key())
  val encrypted = c.doFinal(value.toByteArray(Charsets.UTF_8))
  prefs.edit().putString("data", Base64.encodeToString(encrypted, Base64.NO_WRAP))
   .putString("iv", Base64.encodeToString(c.iv, Base64.NO_WRAP)).apply()
 }
 fun read(): String {
  val data = prefs.getString("data", null) ?: return ""
  val iv = prefs.getString("iv", null) ?: return ""
  return try {
   val c = Cipher.getInstance("AES/GCM/NoPadding")
   c.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, Base64.decode(iv, Base64.NO_WRAP)))
   String(c.doFinal(Base64.decode(data, Base64.NO_WRAP)), Charsets.UTF_8)
  } catch (_: Exception) { "" }
 }
 private fun key(): SecretKey {
  val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
  (ks.getKey(alias, null) as? SecretKey)?.let { return it }
  val g = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
  g.init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
   .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
   .setRandomizedEncryptionRequired(true).build())
  return g.generateKey()
 }
}
