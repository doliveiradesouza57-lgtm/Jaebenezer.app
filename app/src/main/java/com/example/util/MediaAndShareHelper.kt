package com.example.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.net.URLEncoder

object MediaAndShareHelper {

  fun createTempCargoPhotoUri(context: Context): Uri {
    val dir = File(context.cacheDir, "cargo_photos").apply { mkdirs() }
    val file = File(dir, "carga_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
      context,
      "${context.packageName}.fileprovider",
      file,
    )
  }

  fun openWhatsApp(context: Context, phoneDigits: String, message: String) {
    val cleanPhone = phoneDigits.filter { it.isDigit() }
    val encodedMessage = URLEncoder.encode(message, "UTF-8")
    val url = if (cleanPhone.isNotBlank()) {
      "https://wa.me/$cleanPhone?text=$encodedMessage"
    } else {
      "https://wa.me/?text=$encodedMessage"
    }

    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    try {
      context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
      copyToClipboard(context, message)
      Toast.makeText(
        context,
        "WhatsApp não encontrado. A mensagem foi copiada para a área de transferência.",
        Toast.LENGTH_LONG,
      ).show()
    }
  }

  fun shareOrderWithPhoto(
    context: Context,
    photoUriString: String,
    message: String,
  ) {
    val uri = Uri.parse(photoUriString)
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "image/*"
      putExtra(Intent.EXTRA_STREAM, uri)
      putExtra(Intent.EXTRA_TEXT, message)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(shareIntent, "Enviar pedido com foto da carga")
    try {
      context.startActivity(chooser)
    } catch (_: ActivityNotFoundException) {
      Toast.makeText(
        context,
        "Nenhum aplicativo disponível para compartilhar a foto.",
        Toast.LENGTH_SHORT,
      ).show()
    }
  }

  fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Orçamento Jaebenezer", text))
  }
}
