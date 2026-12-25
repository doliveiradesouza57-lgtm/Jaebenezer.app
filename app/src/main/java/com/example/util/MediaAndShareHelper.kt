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

  fun shareOrderWithPhotos(
    context: Context,
    photoUriStrings: List<String>,
    message: String,
  ) {
    if (photoUriStrings.isEmpty()) return

    val uris = photoUriStrings.map { Uri.parse(it) }
    val shareIntent = if (uris.size == 1) {
      Intent(Intent.ACTION_SEND).apply {
        type = "image/*"
        putExtra(Intent.EXTRA_STREAM, uris.first())
        putExtra(Intent.EXTRA_TEXT, message)
        clipData = ClipData.newRawUri("Foto da carga", uris.first())
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    } else {
      val clipData = ClipData.newRawUri("Fotos da carga", uris.first()).apply {
        uris.drop(1).forEach { addItem(ClipData.Item(it)) }
      }
      Intent(Intent.ACTION_SEND_MULTIPLE).apply {
        type = "image/*"
        putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        putExtra(Intent.EXTRA_TEXT, message)
        this.clipData = clipData
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    }

    val title = if (uris.size == 1) {
      "Enviar pedido com foto da carga"
    } else {
      "Enviar pedido com ${uris.size} fotos da carga"
    }
    val chooser = Intent.createChooser(shareIntent, title)
    try {
      context.startActivity(chooser)
    } catch (_: ActivityNotFoundException) {
      Toast.makeText(
        context,
        "Nenhum aplicativo disponível para compartilhar as fotos.",
        Toast.LENGTH_SHORT,
      ).show()
    }
  }

  fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Orçamento Jaebenezer", text))
  }
}
